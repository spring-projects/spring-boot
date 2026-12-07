/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.graphql.autoconfigure.servlet;

import java.time.Duration;
import java.util.Map;
import java.util.Optional;

import graphql.schema.idl.TypeRuntimeWiring;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.assertj.core.api.ThrowingConsumer;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.predicate.RuntimeHintsPredicates;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.graphql.autoconfigure.GraphQlAutoConfiguration;
import org.springframework.boot.graphql.autoconfigure.GraphQlTestDataFetchers;
import org.springframework.boot.http.converter.autoconfigure.HttpMessageConvertersAutoConfiguration;
import org.springframework.boot.http.converter.autoconfigure.ServerHttpMessageConvertersCustomizer;
import org.springframework.boot.jackson.autoconfigure.JacksonAutoConfiguration;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.boot.testsupport.classpath.resources.WithResource;
import org.springframework.boot.webmvc.autoconfigure.DispatcherServletAutoConfiguration;
import org.springframework.boot.webmvc.autoconfigure.WebMvcAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.graphql.execution.RuntimeWiringConfigurer;
import org.springframework.graphql.server.WebGraphQlHandler;
import org.springframework.graphql.server.WebGraphQlInterceptor;
import org.springframework.graphql.server.webmvc.GraphQlHttpHandler;
import org.springframework.graphql.server.webmvc.GraphQlSseHandler;
import org.springframework.graphql.server.webmvc.GraphQlWebSocketHandler;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import org.springframework.web.servlet.HandlerMapping;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.support.RouterFunctionMapping;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import org.springframework.web.socket.server.support.WebSocketHandlerMapping;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/**
 * Tests for {@link GraphQlWebMvcAutoConfiguration}.
 *
 * @author Brian Clozel
 */
@WithResource(name = "graphql/types/book.graphqls", content = """
		type Book {
		    id: ID
		    name: String
		    pageCount: Int
		    author: String
		}
		""")
@WithResource(name = "graphql/schema.graphqls", content = """
		type Query {
		    greeting(name: String! = "Spring"): String!
		    bookById(id: ID): Book
		    books: BookConnection
		}

		type Subscription {
		    booksOnSale(minPages: Int) : Book!
		}
		""")
class GraphQlWebMvcAutoConfigurationTests {

	private final WebApplicationContextRunner contextRunner = new WebApplicationContextRunner()
		.withConfiguration(AutoConfigurations.of(DispatcherServletAutoConfiguration.class,
				WebMvcAutoConfiguration.class, HttpMessageConvertersAutoConfiguration.class,
				JacksonAutoConfiguration.class, GraphQlAutoConfiguration.class, GraphQlWebMvcAutoConfiguration.class))
		.withUserConfiguration(DataFetchersConfiguration.class, CustomWebInterceptor.class)
		.withPropertyValues("spring.main.web-application-type=servlet", "spring.graphql.graphiql.enabled=true",
				"spring.graphql.schema.printer.enabled=true", "spring.graphql.cors.allowed-origins=https://example.com",
				"spring.graphql.cors.allowed-methods=POST", "spring.graphql.cors.allow-credentials=true");

	@Test
	void shouldContributeDefaultBeans() {
		this.contextRunner.run((context) -> assertThat(context).hasSingleBean(GraphQlHttpHandler.class)
			.hasSingleBean(WebGraphQlHandler.class)
			.doesNotHaveBean(GraphQlWebSocketHandler.class));
	}

	@Test
	void shouldConfigureSseTimeout() {
		this.contextRunner.withPropertyValues("spring.graphql.http.sse.timeout=10s").run((context) -> {
			assertThat(context).hasSingleBean(GraphQlSseHandler.class);
			GraphQlSseHandler handler = context.getBean(GraphQlSseHandler.class);
			assertThat(handler).hasFieldOrPropertyWithValue("timeout", Duration.ofSeconds(10));
		});
	}

	@Test
	void shouldConfigureSseKeepAlive() {
		this.contextRunner.withPropertyValues("spring.graphql.http.sse.keep-alive=5s").run((context) -> {
			assertThat(context).hasSingleBean(GraphQlSseHandler.class);
			GraphQlSseHandler handler = context.getBean(GraphQlSseHandler.class);
			assertThat(handler).hasFieldOrPropertyWithValue("keepAliveDuration", Duration.ofSeconds(5));
		});
	}

	@Test
	void shouldConfigureHttpMethods() {
		this.contextRunner.withPropertyValues("spring.graphql.http.methods=GET,POST").run((context) -> {
			GraphQlHttpHandler handler = context.getBean(GraphQlHttpHandler.class);
			assertThat(handler.getHttpMethods()).containsExactlyInAnyOrder(HttpMethod.GET, HttpMethod.POST);
		});
	}

	@Test
	void shouldConfigureSseMethods() {
		this.contextRunner.withPropertyValues("spring.graphql.http.sse.methods=GET,POST").run((context) -> {
			GraphQlSseHandler handler = context.getBean(GraphQlSseHandler.class);
			assertThat(handler.getHttpMethods()).containsExactlyInAnyOrder(HttpMethod.GET, HttpMethod.POST);
		});
	}

	@Test
	void httpGetQueryShouldWorkWhenConfigured() {
		this.contextRunner.withPropertyValues("spring.graphql.http.methods=GET,POST").run((context) -> {
			MockMvcTester mvc = MockMvcTester.from(context);
			String query = "{ bookById(id: \"book-1\"){ id name pageCount author } }";
			assertThat(mvc.get().uri("/graphql?query={query}", query).accept(MediaType.APPLICATION_GRAPHQL_RESPONSE))
				.hasStatusOk()
				.bodyJson()
				.extractingPath("data.bookById.name")
				.asString()
				.isEqualTo("GraphQL for beginners");
		});
	}

	@Test
	void sseSubscriptionShouldWorkWithGetWhenConfigured() {
		this.contextRunner.withPropertyValues("spring.graphql.http.sse.methods=GET,POST").run((context) -> {
			MockMvcTester mvc = MockMvcTester.from(context);
			String query = "subscription TestSubscription { booksOnSale(minPages: 50){ id name pageCount author } }";
			assertThat(mvc.get().uri("/graphql?query={query}", query).accept(MediaType.TEXT_EVENT_STREAM)).hasStatusOk()
				.hasContentTypeCompatibleWith(MediaType.TEXT_EVENT_STREAM);
		});
	}

	@Test
	void simpleQueryShouldWork() {
		withMockMvc((mvc) -> {
			String query = "{ bookById(id: \\\"book-1\\\"){ id name pageCount author } }";
			assertThat(mvc.post().uri("/graphql").content("{\"query\": \"" + query + "\"}")).satisfies((result) -> {
				assertThat(result).hasStatusOk().hasContentTypeCompatibleWith(MediaType.APPLICATION_GRAPHQL_RESPONSE);
				assertThat(result).bodyJson()
					.extractingPath("data.bookById.name")
					.asString()
					.isEqualTo("GraphQL for beginners");
			});
		});
	}

	@Test
	void SseSubscriptionShouldWork() {
		withMockMvc((mvc) -> {
			String query = "{ booksOnSale(minPages: 50){ id name pageCount author } }";
			assertThat(mvc.post()
				.uri("/graphql")
				.accept(MediaType.TEXT_EVENT_STREAM)
				.content("{\"query\": \"subscription TestSubscription " + query + "\"}")).satisfies((result) -> {
					assertThat(result).hasStatusOk().hasContentTypeCompatibleWith(MediaType.TEXT_EVENT_STREAM);
					assertThat(result).bodyText()
						.containsSubsequence("event:next",
								"data: {\"data\":{\"booksOnSale\":{\"id\":\"book-1\",\"name\":\"GraphQL for beginners\",\"pageCount\":100,\"author\":\"John GraphQL\"}}}",
								"event:next",
								"data: {\"data\":{\"booksOnSale\":{\"id\":\"book-2\",\"name\":\"Harry Potter and the Philosopher's Stone\",\"pageCount\":223,\"author\":\"Joanne Rowling\"}}}");
				});
		});
	}

	@Test
	void unsupportedContentTypeShouldBeRejected() {
		withMockMvc((mvc) -> {
			String query = "{ bookById(id: \\\"book-1\\\"){ id name pageCount author } }";
			assertThat(mvc.post()
				.uri("/graphql")
				.content("{\"query\": \"" + query + "\"}")
				.contentType(MediaType.TEXT_PLAIN)).hasStatus(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
				.headers()
				.hasValue("Accept", "application/json");
		});
	}

	@Test
	void httpGetQueryShouldBeRejected() {
		withMockMvc((mvc) -> {
			String query = "{ bookById(id: \\\"book-1\\\"){ id name pageCount author } }";
			assertThat(mvc.get().uri("/graphql?query={query}", "{\"query\": \"" + query + "\"}"))
				.hasStatus(HttpStatus.METHOD_NOT_ALLOWED)
				.headers()
				.hasValue("Allow", "POST");
		});
	}

	@Test
	void httpOptionsShouldAdvertiseAllowedMethods() {
		withMockMvc((mvc) -> assertThat(mvc.options().uri("/graphql")).hasStatus(HttpStatus.NO_CONTENT)
			.headers()
			.hasValue("Allow", "POST,OPTIONS"));
	}

	@Test
	void httpOptionsShouldAdvertiseConfiguredMethods() {
		this.contextRunner.withPropertyValues("spring.graphql.http.methods=GET,POST").run((context) -> {
			MockMvcTester mvc = MockMvcTester.from(context);
			MvcTestResult result = mvc.options().uri("/graphql").exchange();
			assertThat(result).hasStatus(HttpStatus.NO_CONTENT);
			assertThat(result.getResponse().getHeader("Allow")).isNotNull()
				.satisfies((allow) -> assertThat(allow.split(",")).containsExactlyInAnyOrder("GET", "POST", "OPTIONS"));
		});
	}

	@Test
	void shouldRejectMissingQuery() {
		withMockMvc((mvc) -> assertThat(mvc.post().uri("/graphql").content("{}")).hasStatus(HttpStatus.BAD_REQUEST));
	}

	@Test
	void shouldRejectQueryWithInvalidJson() {
		withMockMvc((mvc) -> assertThat(mvc.post().uri("/graphql").content(":)")).hasStatus(HttpStatus.BAD_REQUEST));
	}

	@Test
	void shouldConfigureWebInterceptors() {
		withMockMvc((mvc) -> {
			String query = "{ bookById(id: \\\"book-1\\\"){ id name pageCount author } }";
			assertThat(mvc.post().uri("/graphql").content("{\"query\": \"" + query + "\"}")).hasStatusOk()
				.headers()
				.hasValue("X-Custom-Header", "42");
		});
	}

	@Test
	void shouldExposeSchemaEndpoint() {
		withMockMvc((mvc) -> assertThat(mvc.get().uri("/graphql/schema")).hasStatusOk()
			.hasContentType(MediaType.TEXT_PLAIN)
			.bodyText()
			.contains("type Book"));
	}

	@Test
	void shouldExposeGraphiqlEndpoint() {
		withMockMvc((mvc) -> {
			assertThat(mvc.get().uri("/graphiql")).hasStatus3xxRedirection()
				.hasRedirectedUrl("http://localhost/graphiql?path=/graphql");
			assertThat(mvc.get().uri("/graphiql?path=/graphql")).hasStatusOk()
				.contentType()
				.isEqualTo(MediaType.TEXT_HTML);
		});
	}

	@Test
	void shouldSupportCors() {
		withMockMvc((mvc) -> {
			String query = "{" + "  bookById(id: \\\"book-1\\\"){ " + "    id" + "    name" + "    pageCount"
					+ "    author" + "  }" + "}";
			assertThat(mvc.post()
				.uri("/graphql")
				.header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST")
				.header(HttpHeaders.ORIGIN, "https://example.com")
				.content("{\"query\": \"" + query + "\"}"))
				.satisfies((result) -> assertThat(result).hasStatusOk()
					.headers()
					.hasValue(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "https://example.com")
					.hasValue(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS, "true"));
		});
	}

	@Test
	void shouldConfigureWebSocketBeans() {
		this.contextRunner.withPropertyValues("spring.graphql.websocket.path=/ws").run((context) -> {
			assertThat(context).hasSingleBean(GraphQlWebSocketHandler.class);
			assertThat(context.getBeanProvider(HandlerMapping.class).orderedStream().toList()).containsSubsequence(
					context.getBean(WebSocketHandlerMapping.class), context.getBean(RouterFunctionMapping.class),
					context.getBean(RequestMappingHandlerMapping.class));
		});
	}

	@Test
	void shouldApplyJsonCustomizersInOrderB() {
		this.contextRunner.withPropertyValues("spring.graphql.websocket.path=/ws")
			.withUserConfiguration(CustomJsonConverterConfiguration.class)
			.run((context) -> {
				assertThat(context).hasSingleBean(GraphQlWebSocketHandler.class);
				ServerHttpMessageConvertersCustomizer before = context.getBean("before",
						ServerHttpMessageConvertersCustomizer.class);
				ServerHttpMessageConvertersCustomizer after = context.getBean("after",
						ServerHttpMessageConvertersCustomizer.class);
				InOrder ordered = inOrder(before, after);
				ordered.verify(before).customize(any());
				ordered.verify(after).customize(any());
			});
	}

	@Test
	void shouldConfigureWebSocketProperties() {
		this.contextRunner
			.withPropertyValues("spring.graphql.websocket.path=/ws",
					"spring.graphql.websocket.connection-init-timeout=120s", "spring.graphql.websocket.keep-alive=30s",
					"spring.graphql.cors.allowed-origins=https://example.com")
			.run((context) -> {
				assertThat(context).hasSingleBean(GraphQlWebSocketHandler.class);
				GraphQlWebSocketHandler graphQlWebSocketHandler = context.getBean(GraphQlWebSocketHandler.class);
				assertThat(graphQlWebSocketHandler).extracting("initTimeoutDuration")
					.isEqualTo(Duration.ofSeconds(120));
				assertThat(graphQlWebSocketHandler).extracting("keepAliveDuration").isEqualTo(Duration.ofSeconds(30));
				assertThat(graphQlWebSocketHandler).extracting("corsConfiguration")
					.extracting("allowedOrigins")
					.asInstanceOf(InstanceOfAssertFactories.LIST)
					.containsExactly("https://example.com");
			});
	}

	@Test
	void routerFunctionShouldHaveOrderZero() {
		this.contextRunner.withUserConfiguration(CustomRouterFunctions.class).run((context) -> {
			Map<String, ?> beans = context.getBeansOfType(RouterFunction.class);
			Object[] ordered = context.getBeanProvider(RouterFunction.class).orderedStream().toArray();
			assertThat(beans.get("before")).isSameAs(ordered[0]);
			assertThat(beans.get("graphQlRouterFunction")).isSameAs(ordered[1]);
			assertThat(beans.get("after")).isSameAs(ordered[2]);
		});
	}

	@Test
	void shouldRegisterHints() {
		RuntimeHints hints = new RuntimeHints();
		new GraphQlWebMvcAutoConfiguration.GraphiQlResourceHints().registerHints(hints, getClass().getClassLoader());
		assertThat(RuntimeHintsPredicates.resource().forResource("graphiql/index.html")).accepts(hints);
	}

	private void withMockMvc(ThrowingConsumer<MockMvcTester> mvc) {
		this.contextRunner.run((context) -> {
			MockMvcTester mockMVc = MockMvcTester.from(context,
					(builder) -> builder
						.defaultRequest(post("/graphql").contentType(MediaType.APPLICATION_JSON)
							.accept(MediaType.APPLICATION_GRAPHQL_RESPONSE))
						.build());
			mvc.accept(mockMVc);
		});
	}

	@Configuration(proxyBeanMethods = false)
	static class DataFetchersConfiguration {

		@Bean
		RuntimeWiringConfigurer bookDataFetcher() {
			return (builder) -> {
				builder.type(TypeRuntimeWiring.newTypeWiring("Query")
					.dataFetcher("bookById", GraphQlTestDataFetchers.getBookByIdDataFetcher()));
				builder.type(TypeRuntimeWiring.newTypeWiring("Subscription")
					.dataFetcher("booksOnSale", GraphQlTestDataFetchers.getBooksOnSaleDataFetcher()));
			};
		}

	}

	@Configuration(proxyBeanMethods = false)
	static class CustomWebInterceptor {

		@Bean
		WebGraphQlInterceptor customWebGraphQlInterceptor() {
			return (webInput, interceptorChain) -> interceptorChain.next(webInput)
				.doOnNext((output) -> output.getResponseHeaders().add("X-Custom-Header", "42"));
		}

	}

	@Configuration(proxyBeanMethods = false)
	static class CustomJsonConverterConfiguration {

		@Bean
		@Order(1)
		ServerHttpMessageConvertersCustomizer after() {
			return mock();
		}

		@Bean
		@Order(-1)
		ServerHttpMessageConvertersCustomizer before() {
			return mock();
		}

	}

	@Configuration
	static class CustomRouterFunctions {

		@Bean
		@Order(-1)
		RouterFunction<?> before() {
			return (r) -> Optional.empty();
		}

		@Bean
		@Order(1)
		RouterFunction<?> after() {
			return (r) -> Optional.empty();
		}

	}

}

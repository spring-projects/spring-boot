/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.grpc.test.autoconfigure;

import io.grpc.BindableService;
import io.grpc.inprocess.InProcessServerBuilder;
import io.grpc.stub.AbstractStub;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.grpc.client.autoconfigure.GrpcClientAutoConfiguration;
import org.springframework.boot.grpc.server.autoconfigure.GrpcServerAutoConfiguration;
import org.springframework.boot.grpc.server.autoconfigure.GrpcServerProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.grpc.client.ClientInterceptorsConfigurer;
import org.springframework.grpc.client.GrpcChannelFactory;
import org.springframework.grpc.server.GrpcServerFactory;
import org.springframework.grpc.server.InProcessGrpcServerFactory;
import org.springframework.grpc.server.ServerServiceDefinitionFilter;
import org.springframework.grpc.server.lifecycle.GrpcServerLifecycle;
import org.springframework.grpc.server.service.GrpcServiceConfigurer;
import org.springframework.grpc.server.service.GrpcServiceDiscoverer;

/**
 * Auto-configuration for an in-process test gRPC transport.
 *
 * @author Chris Bono
 * @author Dave Syer
 * @author Andrey Litvitski
 * @author Phillip Webb
 * @since 4.1.0
 * @see AutoConfigureTestGrpcTransport
 */
@AutoConfiguration(before = { GrpcServerAutoConfiguration.class, GrpcClientAutoConfiguration.class })
@ConditionalOnClass({ InProcessServerBuilder.class, InProcessGrpcServerFactory.class })
public final class TestGrpcTransportAutoConfiguration {

	private static final String address = InProcessServerBuilder.generateName();

	@Configuration(proxyBeanMethods = false)
	@ConditionalOnClass(GrpcServerFactory.class)
	@ConditionalOnBean(BindableService.class)
	static class TestGrpcServerTransportAutoConfiguration {

		@Bean
		@Order(Ordered.HIGHEST_PRECEDENCE)
		TestGrpcServerFactory testGrpcServerFactory(GrpcServiceDiscoverer serviceDiscoverer,
				GrpcServiceConfigurer serviceConfigurer, ObjectProvider<ServerServiceDefinitionFilter> serviceFilter) {
			TestGrpcServerFactory factory = new TestGrpcServerFactory(address);
			serviceFilter.ifAvailable(factory::setServiceFilter);
			serviceDiscoverer.findServices()
				.stream()
				.map((spec) -> serviceConfigurer.configure(spec, factory))
				.forEach(factory::addService);
			return factory;
		}

		@Bean
		@Order(Ordered.HIGHEST_PRECEDENCE)
		GrpcServerLifecycle testGrpcServerLifecycle(TestGrpcServerFactory testGrpcServerFactory,
				GrpcServerProperties properties, ApplicationEventPublisher eventPublisher) {
			return new GrpcServerLifecycle(testGrpcServerFactory, properties.getShutdown().getGracePeriod(),
					eventPublisher);
		}

	}

	@Configuration(proxyBeanMethods = false)
	@ConditionalOnClass({ AbstractStub.class, GrpcChannelFactory.class })
	static class TestGrpcClientTransportAutoConfiguration {

		@Bean
		@ConditionalOnMissingBean
		ClientInterceptorsConfigurer grpcClientInterceptorsConfigurer(ApplicationContext applicationContext) {
			return new ClientInterceptorsConfigurer(applicationContext);
		}

		@Bean
		@Order(Ordered.HIGHEST_PRECEDENCE)
		TestGrpcChannelFactory testGrpcChannelFactory(ClientInterceptorsConfigurer interceptorsConfigurer) {
			return new TestGrpcChannelFactory(address, interceptorsConfigurer);
		}

	}

}

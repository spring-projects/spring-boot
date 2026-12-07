/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.opentelemetry.autoconfigure.logging.otlp;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

import javax.net.ssl.X509TrustManager;

import io.opentelemetry.api.metrics.MeterProvider;
import io.opentelemetry.exporter.otlp.http.logs.OtlpHttpLogRecordExporter;
import io.opentelemetry.exporter.otlp.logs.OtlpGrpcLogRecordExporter;
import io.opentelemetry.sdk.logs.SdkLoggerProviderBuilder;
import io.opentelemetry.sdk.logs.export.LogRecordExporter;
import okhttp3.HttpUrl;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.ssl.SslAutoConfiguration;
import org.springframework.boot.context.annotation.ImportCandidates;
import org.springframework.boot.opentelemetry.autoconfigure.OpenTelemetrySdkAutoConfiguration;
import org.springframework.boot.opentelemetry.autoconfigure.OtlpProperties;
import org.springframework.boot.opentelemetry.autoconfigure.logging.OpenTelemetryLoggingAutoConfiguration;
import org.springframework.boot.opentelemetry.autoconfigure.logging.SdkLoggerProviderBuilderCustomizer;
import org.springframework.boot.opentelemetry.autoconfigure.logging.otlp.OtlpLoggingConfigurations.ConnectionDetails.PropertiesOtlpLoggingConnectionDetails;
import org.springframework.boot.ssl.SslBundle;
import org.springframework.boot.test.context.FilteredClassLoader;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.testsupport.classpath.resources.WithPackageResources;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link OtlpLoggingAutoConfiguration}.
 *
 * @author Toshiaki Maki
 * @author Moritz Halbritter
 */
class OtlpLoggingAutoConfigurationTests {

	private final ApplicationContextRunner contextRunner;

	OtlpLoggingAutoConfigurationTests() {
		this.contextRunner = new ApplicationContextRunner()
			.withConfiguration(AutoConfigurations.of(OpenTelemetrySdkAutoConfiguration.class,
					OpenTelemetryLoggingAutoConfiguration.class, OtlpLoggingAutoConfiguration.class));
	}

	@Test
	void registeredInAutoConfigurationImports() {
		assertThat(ImportCandidates.load(AutoConfiguration.class, null).getCandidates())
			.contains(OtlpLoggingAutoConfiguration.class.getName());
	}

	@ParameterizedTest
	@ValueSource(strings = { "io.opentelemetry.sdk.logs", "io.opentelemetry.api",
			"io.opentelemetry.exporter.otlp.http.logs" })
	void whenOpenTelemetryIsNotOnClasspathDoesNotProvideBeans(String packageName) {
		this.contextRunner.withClassLoader(new FilteredClassLoader(packageName)).run((context) -> {
			assertThat(context).doesNotHaveBean(OtlpLoggingConnectionDetails.class);
			assertThat(context).doesNotHaveBean(OtlpHttpLogRecordExporter.class);
		});
	}

	@Test
	void whenHasEndpointPropertyProvidesBeans() {
		this.contextRunner
			.withPropertyValues("management.opentelemetry.logging.export.otlp.endpoint=http://localhost:4318/v1/logs")
			.run((context) -> {
				assertThat(context).hasSingleBean(OtlpLoggingConnectionDetails.class);
				OtlpLoggingConnectionDetails connectionDetails = context.getBean(OtlpLoggingConnectionDetails.class);
				assertThat(connectionDetails.getUrl(Transport.HTTP)).isEqualTo("http://localhost:4318/v1/logs");
				assertThat(context).hasSingleBean(OtlpHttpLogRecordExporter.class);
				assertThat(context).hasSingleBean(LogRecordExporter.class);
			});
	}

	@Test
	void customConnectionDetailsReplacePropertyBasedConnectionDetails() {
		OtlpLoggingConnectionDetails details = mock(OtlpLoggingConnectionDetails.class);
		given(details.getUrl(Transport.HTTP)).willReturn("http://localhost:4318/v1/logs");
		this.contextRunner
			.withPropertyValues("management.opentelemetry.logging.export.otlp.endpoint=http://localhost:4319/v1/logs")
			.withBean("customOtlpLoggingConnectionDetails", OtlpLoggingConnectionDetails.class, () -> details)
			.run((context) -> {
				assertThat(context).hasSingleBean(OtlpLoggingConnectionDetails.class);
				assertThat(context).hasBean("customOtlpLoggingConnectionDetails");
				assertThat(context.getBean(OtlpLoggingConnectionDetails.class).getUrl(Transport.HTTP))
					.isEqualTo("http://localhost:4318/v1/logs");
			});
	}

	@Test
	void whenHasNoEndpointPropertyDoesNotProvideBeans() {
		this.contextRunner.run((context) -> {
			assertThat(context).doesNotHaveBean(OtlpLoggingConnectionDetails.class);
			assertThat(context).doesNotHaveBean(OtlpHttpLogRecordExporter.class);
		});
	}

	@Test
	void whenOpenTelemetryLoggingExportEnabledPropertyIsFalseProvidesExpectedBeans() {
		this.contextRunner
			.withPropertyValues("management.logging.export.otlp.enabled=false",
					"management.opentelemetry.logging.export.otlp.endpoint=http://localhost:4318/v1/logs")
			.run((context) -> {
				assertThat(context).hasSingleBean(OtlpLoggingConnectionDetails.class);
				assertThat(context).doesNotHaveBean(LogRecordExporter.class);
			});
	}

	@Test
	void whenLoggingExportEnabledPropertyIsFalseNoProvideExpectedBeans() {
		this.contextRunner
			.withPropertyValues("management.logging.export.enabled=false",
					"management.opentelemetry.logging.export.otlp.endpoint=http://localhost:4318/v1/logs")
			.run((context) -> {
				assertThat(context).hasSingleBean(OtlpLoggingConnectionDetails.class);
				assertThat(context).doesNotHaveBean(LogRecordExporter.class);
			});
	}

	@Test
	void whenHasCustomHttpExporterDoesNotProvideExporterBean() {
		this.contextRunner.withUserConfiguration(CustomHttpExporterConfiguration.class)
			.run((context) -> assertThat(context).hasBean("customOtlpHttpLogRecordExporter")
				.hasSingleBean(LogRecordExporter.class));
	}

	@Test
	void whenHasCustomGrpcExporterDoesNotProvideExporterBean() {
		this.contextRunner.withUserConfiguration(CustomGrpcExporterConfiguration.class)
			.run((context) -> assertThat(context).hasBean("customOtlpGrpcLogRecordExporter")
				.hasSingleBean(LogRecordExporter.class));
	}

	@Test
	void whenHasCustomLoggingConnectionDetailsDoesNotProvideExporterBean() {
		this.contextRunner.withUserConfiguration(CustomOtlpLoggingConnectionDetailsConfiguration.class)
			.run((context) -> {
				assertThat(context).hasSingleBean(OtlpLoggingConnectionDetails.class)
					.doesNotHaveBean(PropertiesOtlpLoggingConnectionDetails.class);
				OtlpHttpLogRecordExporter otlpHttpLogRecordExporter = context.getBean(OtlpHttpLogRecordExporter.class);
				assertThat(otlpHttpLogRecordExporter).extracting("delegate.httpSender.url")
					.isEqualTo(HttpUrl.get("https://otel.example.com/v1/logs"));
			});
	}

	@Test
	void whenHasNoTransportPropertySetUsesHttpExporter() {
		this.contextRunner
			.withPropertyValues("management.opentelemetry.logging.export.otlp.endpoint=http://localhost:4318/v1/logs")
			.run((context) -> {
				assertThat(context).hasSingleBean(OtlpHttpLogRecordExporter.class);
				assertThat(context).hasSingleBean(LogRecordExporter.class);
				assertThat(context).doesNotHaveBean(OtlpGrpcLogRecordExporter.class);
			});
	}

	@Test
	void whenHasTransportPropertySetToHttpUsesHttpExporter() {
		this.contextRunner
			.withPropertyValues("management.opentelemetry.logging.export.otlp.endpoint=http://localhost:4318/v1/logs",
					"management.opentelemetry.logging.export.otlp.transport=http")
			.run((context) -> {
				assertThat(context).hasSingleBean(OtlpHttpLogRecordExporter.class);
				assertThat(context).hasSingleBean(LogRecordExporter.class);
				assertThat(context).doesNotHaveBean(OtlpGrpcLogRecordExporter.class);
			});
	}

	@Test
	void whenHasTransportPropertySetToGrpcUsesGrpcExporter() {
		this.contextRunner
			.withPropertyValues("management.opentelemetry.logging.export.otlp.endpoint=http://localhost:4318/v1/logs",
					"management.opentelemetry.logging.export.otlp.transport=grpc")
			.run((context) -> {
				assertThat(context).hasSingleBean(OtlpGrpcLogRecordExporter.class);
				assertThat(context).hasSingleBean(LogRecordExporter.class);
				assertThat(context).doesNotHaveBean(OtlpHttpLogRecordExporter.class);
			});
	}

	@Test
	void whenHasMeterProviderBeanAddsItToHttpExporter() {
		this.contextRunner.withUserConfiguration(MeterProviderConfiguration.class)
			.withPropertyValues("management.opentelemetry.logging.export.otlp.endpoint=http://localhost:4318/v1/logs")
			.run((context) -> {
				OtlpHttpLogRecordExporter otlpHttpLogRecordExporter = context.getBean(OtlpHttpLogRecordExporter.class);
				assertThat(otlpHttpLogRecordExporter.toBuilder())
					.extracting("delegate.meterProviderSupplier", InstanceOfAssertFactories.type(Supplier.class))
					.satisfies((meterProviderSupplier) -> assertThat(meterProviderSupplier.get())
						.isSameAs(MeterProviderConfiguration.meterProvider));
			});
	}

	@Test
	void whenHasMeterProviderBeanAddsItToGrpcExporter() {
		this.contextRunner.withUserConfiguration(MeterProviderConfiguration.class)
			.withPropertyValues("management.opentelemetry.logging.export.otlp.endpoint=http://localhost:4318/v1/logs",
					"management.opentelemetry.logging.export.otlp.transport=grpc")
			.run((context) -> {
				OtlpGrpcLogRecordExporter otlpGrpcLogRecordExporter = context.getBean(OtlpGrpcLogRecordExporter.class);
				assertThat(otlpGrpcLogRecordExporter.toBuilder())
					.extracting("delegate.meterProviderSupplier", InstanceOfAssertFactories.type(Supplier.class))
					.satisfies((meterProviderSupplier) -> assertThat(meterProviderSupplier.get())
						.isSameAs(MeterProviderConfiguration.meterProvider));
			});
	}

	@Test
	void shouldCustomizeHttpTransportWithOtlpHttpLogRecordExporterBuilderCustomizer() {
		Duration connectTimeout = Duration.ofMinutes(20);
		Duration timeout = Duration.ofMinutes(10);
		this.contextRunner
			.withBean("httpCustomizer1", OtlpHttpLogRecordExporterBuilderCustomizer.class,
					() -> (builder) -> builder.setConnectTimeout(connectTimeout))
			.withBean("httpCustomizer2", OtlpHttpLogRecordExporterBuilderCustomizer.class,
					() -> (builder) -> builder.setTimeout(timeout))
			.withPropertyValues("management.opentelemetry.logging.export.otlp.endpoint=http://localhost:4318/v1/logs")
			.run((context) -> {
				assertThat(context).hasSingleBean(OtlpHttpLogRecordExporter.class)
					.hasSingleBean(LogRecordExporter.class);
				OtlpHttpLogRecordExporter exporter = context.getBean(OtlpHttpLogRecordExporter.class);
				assertThat(exporter).extracting("delegate.httpSender.client")
					.hasFieldOrPropertyWithValue("connectTimeoutMillis", (int) connectTimeout.toMillis())
					.hasFieldOrPropertyWithValue("callTimeoutMillis", (int) timeout.toMillis());
			});
	}

	@Test
	void shouldCustomizeGrpcTransportWhenEnabledWithOtlpGrpcLogRecordExporterBuilderCustomizer() {
		Duration timeout = Duration.ofMinutes(10);
		Duration connectTimeout = Duration.ofMinutes(20);
		this.contextRunner
			.withBean("grpcCustomizer1", OtlpGrpcLogRecordExporterBuilderCustomizer.class,
					() -> (builder) -> builder.setConnectTimeout(connectTimeout))
			.withBean("grpcCustomizer2", OtlpGrpcLogRecordExporterBuilderCustomizer.class,
					() -> (builder) -> builder.setTimeout(timeout))
			.withPropertyValues("management.opentelemetry.logging.export.otlp.endpoint=http://localhost:4318/v1/logs",
					"management.opentelemetry.logging.export.otlp.transport=grpc")
			.run((context) -> {
				assertThat(context).hasSingleBean(OtlpGrpcLogRecordExporter.class)
					.hasSingleBean(LogRecordExporter.class);
				OtlpGrpcLogRecordExporter exporter = context.getBean(OtlpGrpcLogRecordExporter.class);
				assertThat(exporter).extracting("delegate.grpcSender.client")
					.hasFieldOrPropertyWithValue("connectTimeoutMillis", (int) connectTimeout.toMillis())
					.hasFieldOrPropertyWithValue("callTimeoutMillis", (int) timeout.toMillis());
			});
	}

	@Test
	@WithPackageResources("test.jks")
	void whenHasSslBundleConfiguresHttpExporter() {
		this.contextRunner.withConfiguration(AutoConfigurations.of(SslAutoConfiguration.class))
			.withPropertyValues("management.opentelemetry.logging.export.otlp.endpoint=https://localhost:4318/v1/logs",
					"management.opentelemetry.logging.export.otlp.ssl.bundle=mybundle",
					"spring.ssl.bundle.jks.mybundle.truststore.location=classpath:test.jks")
			.run((context) -> {
				assertThat(context).hasSingleBean(OtlpHttpLogRecordExporter.class);
				OtlpHttpLogRecordExporter exporter = context.getBean(OtlpHttpLogRecordExporter.class);
				assertThat(exporter).extracting("delegate.httpSender.client.sslSocketFactoryOrNull").isNotNull();
				assertThat(exporter).extracting("delegate.httpSender.client.x509TrustManager")
					.isInstanceOf(X509TrustManager.class);
			});
	}

	@Test
	@WithPackageResources("test.jks")
	void whenHasSslBundleConfiguresGrpcExporter() {
		this.contextRunner.withConfiguration(AutoConfigurations.of(SslAutoConfiguration.class))
			.withPropertyValues("management.opentelemetry.logging.export.otlp.endpoint=https://localhost:4318/v1/logs",
					"management.opentelemetry.logging.export.otlp.transport=grpc",
					"management.opentelemetry.logging.export.otlp.ssl.bundle=mybundle",
					"spring.ssl.bundle.jks.mybundle.truststore.location=classpath:test.jks")
			.run((context) -> {
				assertThat(context).hasSingleBean(OtlpGrpcLogRecordExporter.class);
				OtlpGrpcLogRecordExporter exporter = context.getBean(OtlpGrpcLogRecordExporter.class);
				assertThat(exporter).extracting("delegate.grpcSender.client.sslSocketFactoryOrNull").isNotNull();
				assertThat(exporter).extracting("delegate.grpcSender.client.x509TrustManager")
					.isInstanceOf(X509TrustManager.class);
			});
	}

	@Test
	@WithPackageResources("test.jks")
	void whenHasSslBundleWithOptionsFailsToStart() {
		this.contextRunner.withConfiguration(AutoConfigurations.of(SslAutoConfiguration.class))
			.withPropertyValues("management.opentelemetry.logging.export.otlp.endpoint=https://localhost:4318/v1/logs",
					"management.opentelemetry.logging.export.otlp.ssl.bundle=mybundle",
					"spring.ssl.bundle.jks.mybundle.truststore.location=classpath:test.jks",
					"spring.ssl.bundle.jks.mybundle.options.enabled-protocols=TLSv1.3")
			.run((context) -> assertThat(context).getFailure()
				.rootCause()
				.isInstanceOf(IllegalStateException.class)
				.hasMessage("SSL options cannot be specified with OTLP logging"));
	}

	@Test
	void whenCustomConnectionDetailsProvidesSslBundleConfiguresHttpExporter() {
		SslBundle sslBundle = SslBundle.systemDefault();
		OtlpLoggingConnectionDetails connectionDetails = mock(OtlpLoggingConnectionDetails.class);
		given(connectionDetails.getUrl(Transport.HTTP)).willReturn("https://localhost:4318/v1/logs");
		given(connectionDetails.getSslBundle()).willReturn(sslBundle);
		this.contextRunner
			.withBean("customOtlpLoggingConnectionDetails", OtlpLoggingConnectionDetails.class, () -> connectionDetails)
			.run((context) -> {
				assertThat(context).hasSingleBean(OtlpHttpLogRecordExporter.class);
				OtlpHttpLogRecordExporter exporter = context.getBean(OtlpHttpLogRecordExporter.class);
				assertThat(exporter).extracting("delegate.httpSender.client.sslSocketFactoryOrNull").isNotNull();
				assertThat(exporter).extracting("delegate.httpSender.client.x509TrustManager")
					.isInstanceOf(X509TrustManager.class);
			});
	}

	@Test
	void shouldAppendLogsPathToCommonEndpointForHttpTransport() {
		OtlpLoggingProperties properties = new OtlpLoggingProperties();
		properties.setTransport(Transport.HTTP);
		OtlpProperties otlpProperties = new OtlpProperties();
		otlpProperties.setEndpoint("http://localhost:4318");
		PropertiesOtlpLoggingConnectionDetails connectionDetails = new PropertiesOtlpLoggingConnectionDetails(
				properties, otlpProperties, null);
		assertThat(connectionDetails.getUrl(Transport.HTTP)).isEqualTo("http://localhost:4318/v1/logs");
	}

	@Test
	void shouldNotAppendLogsPathToCommonEndpointForGrpcTransport() {
		OtlpLoggingProperties properties = new OtlpLoggingProperties();
		properties.setTransport(Transport.GRPC);
		OtlpProperties otlpProperties = new OtlpProperties();
		otlpProperties.setEndpoint("http://localhost:4318");
		PropertiesOtlpLoggingConnectionDetails connectionDetails = new PropertiesOtlpLoggingConnectionDetails(
				properties, otlpProperties, null);
		assertThat(connectionDetails.getUrl(Transport.GRPC)).isEqualTo("http://localhost:4318");
	}

	@Test
	void shouldNotAppendLogsPathToLoggingSpecificEndpoint() {
		OtlpLoggingProperties properties = new OtlpLoggingProperties();
		properties.setEndpoint("http://localhost:4318/custom/logs");
		OtlpProperties otlpProperties = new OtlpProperties();
		otlpProperties.setEndpoint("http://localhost:4318");
		PropertiesOtlpLoggingConnectionDetails connectionDetails = new PropertiesOtlpLoggingConnectionDetails(
				properties, otlpProperties, null);
		assertThat(connectionDetails.getUrl(Transport.HTTP)).isEqualTo("http://localhost:4318/custom/logs");
	}

	@Test
	void shouldAppendLogsPathToCommonEndpointWithTrailingSlash() {
		OtlpLoggingProperties properties = new OtlpLoggingProperties();
		OtlpProperties otlpProperties = new OtlpProperties();
		otlpProperties.setEndpoint("http://localhost:4318/");
		PropertiesOtlpLoggingConnectionDetails connectionDetails = new PropertiesOtlpLoggingConnectionDetails(
				properties, otlpProperties, null);
		assertThat(connectionDetails.getUrl(Transport.HTTP)).isEqualTo("http://localhost:4318/v1/logs");
	}

	@Configuration(proxyBeanMethods = false)
	public static class MultipleSdkLoggerProviderBuilderCustomizersConfig {

		@Bean
		public SdkLoggerProviderBuilderCustomizer customSdkLoggerProviderBuilderCustomizer1() {
			return new NoopSdkLoggerProviderBuilderCustomizer();
		}

		@Bean
		public SdkLoggerProviderBuilderCustomizer customSdkLoggerProviderBuilderCustomizer2() {
			return new NoopSdkLoggerProviderBuilderCustomizer();
		}

	}

	static class NoopSdkLoggerProviderBuilderCustomizer implements SdkLoggerProviderBuilderCustomizer {

		final AtomicInteger called = new AtomicInteger(0);

		@Override
		public void customize(SdkLoggerProviderBuilder builder) {
			this.called.incrementAndGet();
		}

		int called() {
			return this.called.get();
		}

	}

	@Configuration(proxyBeanMethods = false)
	private static final class MeterProviderConfiguration {

		static final MeterProvider meterProvider = (instrumentationScopeName) -> null;

		@Bean
		MeterProvider meterProvider() {
			return meterProvider;
		}

	}

	@Configuration(proxyBeanMethods = false)
	private static final class CustomHttpExporterConfiguration {

		@Bean
		OtlpHttpLogRecordExporter customOtlpHttpLogRecordExporter() {
			return OtlpHttpLogRecordExporter.builder().build();
		}

	}

	@Configuration(proxyBeanMethods = false)
	private static final class CustomGrpcExporterConfiguration {

		@Bean
		OtlpGrpcLogRecordExporter customOtlpGrpcLogRecordExporter() {
			return OtlpGrpcLogRecordExporter.builder().build();
		}

	}

	@Configuration(proxyBeanMethods = false)
	private static final class CustomOtlpLoggingConnectionDetailsConfiguration {

		@Bean
		OtlpLoggingConnectionDetails customOtlpLoggingConnectionDetails() {
			return (transport) -> "https://otel.example.com/v1/logs";
		}

	}

}

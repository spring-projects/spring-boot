/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.micrometer.tracing.autoconfigure.otlp;

import io.micrometer.registry.otlp.ExemplarContextProvider;
import io.micrometer.registry.otlp.OtlpExemplarContext;
import io.micrometer.tracing.Span;
import io.micrometer.tracing.TraceContext;
import io.micrometer.tracing.Tracer;
import org.jspecify.annotations.Nullable;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.NoneNestedConditions;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.micrometer.tracing.autoconfigure.MicrometerTracingAutoConfiguration;
import org.springframework.boot.micrometer.tracing.autoconfigure.TracingProperties;
import org.springframework.boot.micrometer.tracing.autoconfigure.TracingProperties.Exemplars.Include;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Conditional;
import org.springframework.lang.Contract;
import org.springframework.util.function.SingletonSupplier;

/**
 * {@link EnableAutoConfiguration Auto-configuration} for OTLP (OpenTelemetry Protocol)
 * Exemplars with Micrometer Tracing.
 *
 * @author Jonatan Ivanov
 * @author Moritz Halbritter
 * @since 4.1.0
 */
@AutoConfiguration(
		beforeName = "org.springframework.boot.micrometer.metrics.autoconfigure.export.otlp.OtlpMetricsExportAutoConfiguration",
		after = MicrometerTracingAutoConfiguration.class)
@ConditionalOnBean(Tracer.class)
@ConditionalOnClass({ Tracer.class, ExemplarContextProvider.class })
@EnableConfigurationProperties(TracingProperties.class)
public final class OtlpExemplarsAutoConfiguration {

	@Bean
	@ConditionalOnMissingBean(ExemplarContextProvider.class)
	@Conditional(ExemplarContextProviderNotDisabledCondition.class)
	LazyTracingExemplarContextProvider exemplarContextProvider(ObjectProvider<Tracer> tracerProvider,
			TracingProperties properties) {
		return new LazyTracingExemplarContextProvider(tracerProvider, properties.getExemplars().getInclude());
	}

	static class ExemplarContextProviderNotDisabledCondition extends NoneNestedConditions {

		ExemplarContextProviderNotDisabledCondition() {
			super(ConfigurationPhase.REGISTER_BEAN);
		}

		@ConditionalOnProperty(value = "management.tracing.exemplars.include", havingValue = "none")
		static class NoneIncluded {

		}

	}

	/**
	 * Since the MeterRegistry can depend on the {@link Tracer} (Exemplars) and the
	 * {@link Tracer} can depend on the MeterRegistry (recording metrics), this
	 * {@link ExemplarContextProvider} breaks the cycle by lazily loading the
	 * {@link Tracer}.
	 */
	static class LazyTracingExemplarContextProvider implements ExemplarContextProvider {

		private final SingletonSupplier<Tracer> tracer;

		private final Include include;

		LazyTracingExemplarContextProvider(ObjectProvider<Tracer> tracerProvider, Include include) {
			this.tracer = SingletonSupplier.of(tracerProvider::getObject);
			this.include = include;
		}

		@Override
		public @Nullable OtlpExemplarContext getExemplarContext() {
			Span span = this.tracer.obtain().currentSpan();
			if (isExemplar(span)) {
				TraceContext context = span.context();
				return new OtlpExemplarContext(context.traceId(), context.spanId());
			}
			return null;
		}

		@Contract("null -> false")
		private boolean isExemplar(@Nullable Span span) {
			if (span == null) {
				return false;
			}
			return switch (this.include) {
				case ALL -> true;
				case NONE -> false;
				case SAMPLED_TRACES -> isSampled(span);
			};
		}

		private boolean isSampled(Span span) {
			Boolean sampled = span.context().sampled();
			return sampled != null && sampled;
		}

	}

}

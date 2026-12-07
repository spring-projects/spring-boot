/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.micrometer.tracing.autoconfigure;

import java.util.List;

import io.micrometer.common.annotation.ValueExpressionResolver;
import io.micrometer.common.annotation.ValueResolver;
import io.micrometer.core.instrument.observation.MeterObservationHandler;
import io.micrometer.observation.ObservationHandler;
import io.micrometer.tracing.Tracer;
import io.micrometer.tracing.annotation.DefaultNewSpanParser;
import io.micrometer.tracing.annotation.ImperativeMethodInvocationProcessor;
import io.micrometer.tracing.annotation.MethodInvocationProcessor;
import io.micrometer.tracing.annotation.NewSpanParser;
import io.micrometer.tracing.annotation.SpanAspect;
import io.micrometer.tracing.annotation.SpanTagAnnotationHandler;
import io.micrometer.tracing.handler.DefaultTracingObservationHandler;
import io.micrometer.tracing.handler.PropagatingReceiverTracingObservationHandler;
import io.micrometer.tracing.handler.PropagatingSenderTracingObservationHandler;
import io.micrometer.tracing.handler.TracingObservationHandler;
import io.micrometer.tracing.propagation.Propagator;
import org.aspectj.weaver.Advice;
import org.junit.jupiter.api.Test;

import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.micrometer.observation.autoconfigure.ObservationHandlerGroup;
import org.springframework.boot.test.context.FilteredClassLoader;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link MicrometerTracingAutoConfiguration}.
 *
 * @author Moritz Halbritter
 * @author Jonatan Ivanov
 * @author Brian Clozel
 */
class MicrometerTracingAutoConfigurationTests {

	private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
		.withPropertyValues("management.observations.annotations.enabled=true")
		.withBean(ValueExpressionResolver.class, () -> mock(ValueExpressionResolver.class))
		.withConfiguration(AutoConfigurations.of(MicrometerTracingAutoConfiguration.class));

	@Test
	void shouldSupplyBeans() {
		this.contextRunner.withUserConfiguration(TracerConfiguration.class, PropagatorConfiguration.class)
			.run((context) -> {
				assertThat(context).hasSingleBean(DefaultTracingObservationHandler.class);
				assertThat(context).hasSingleBean(PropagatingReceiverTracingObservationHandler.class);
				assertThat(context).hasSingleBean(PropagatingSenderTracingObservationHandler.class);
				assertThat(context).hasSingleBean(DefaultNewSpanParser.class);
				assertThat(context).hasSingleBean(ImperativeMethodInvocationProcessor.class);
				assertThat(context).hasSingleBean(SpanAspect.class);
				assertThat(context).hasSingleBean(SpanTagAnnotationHandler.class);
			});
	}

	@Test
	@SuppressWarnings("rawtypes")
	void shouldSupplyBeansInCorrectOrder() {
		this.contextRunner.withUserConfiguration(TracerConfiguration.class, PropagatorConfiguration.class)
			.run((context) -> {
				List<TracingObservationHandler> tracingObservationHandlers = context
					.getBeanProvider(TracingObservationHandler.class)
					.orderedStream()
					.toList();
				assertThat(tracingObservationHandlers).hasSize(3);
				assertThat(tracingObservationHandlers.get(0))
					.isInstanceOf(PropagatingReceiverTracingObservationHandler.class);
				assertThat(tracingObservationHandlers.get(1))
					.isInstanceOf(PropagatingSenderTracingObservationHandler.class);
				assertThat(tracingObservationHandlers.get(2)).isInstanceOf(DefaultTracingObservationHandler.class);
			});
	}

	@Test
	void shouldBackOffOnCustomBeans() {
		this.contextRunner.withUserConfiguration(TracerConfiguration.class, CustomConfiguration.class)
			.run((context) -> {
				assertThat(context).hasBean("customDefaultTracingObservationHandler");
				assertThat(context).hasSingleBean(DefaultTracingObservationHandler.class);
				assertThat(context).hasBean("customPropagatingReceiverTracingObservationHandler");
				assertThat(context).hasSingleBean(PropagatingReceiverTracingObservationHandler.class);
				assertThat(context).hasBean("customPropagatingSenderTracingObservationHandler");
				assertThat(context).hasSingleBean(PropagatingSenderTracingObservationHandler.class);
				assertThat(context).hasBean("customDefaultNewSpanParser");
				assertThat(context).hasSingleBean(DefaultNewSpanParser.class);
				assertThat(context).hasBean("customImperativeMethodInvocationProcessor");
				assertThat(context).hasSingleBean(ImperativeMethodInvocationProcessor.class);
				assertThat(context).hasBean("customSpanAspect");
				assertThat(context).hasSingleBean(SpanAspect.class);
				assertThat(context).hasBean("customSpanTagAnnotationHandler");
				assertThat(context).hasSingleBean(SpanTagAnnotationHandler.class);
			});
	}

	@Test
	void shouldNotSupplyBeansIfMicrometerIsMissing() {
		this.contextRunner.withClassLoader(new FilteredClassLoader("io.micrometer")).run((context) -> {
			assertThat(context).doesNotHaveBean(DefaultTracingObservationHandler.class);
			assertThat(context).doesNotHaveBean(PropagatingReceiverTracingObservationHandler.class);
			assertThat(context).doesNotHaveBean(PropagatingSenderTracingObservationHandler.class);
			assertThat(context).doesNotHaveBean(DefaultNewSpanParser.class);
			assertThat(context).doesNotHaveBean(ImperativeMethodInvocationProcessor.class);
			assertThat(context).doesNotHaveBean(SpanAspect.class);
		});
	}

	@Test
	void shouldNotSupplyBeansIfTracerIsMissing() {
		this.contextRunner.withUserConfiguration(PropagatorConfiguration.class).run((context) -> {
			assertThat(context).doesNotHaveBean(DefaultTracingObservationHandler.class);
			assertThat(context).doesNotHaveBean(PropagatingReceiverTracingObservationHandler.class);
			assertThat(context).doesNotHaveBean(PropagatingSenderTracingObservationHandler.class);
			assertThat(context).doesNotHaveBean(DefaultNewSpanParser.class);
			assertThat(context).doesNotHaveBean(ImperativeMethodInvocationProcessor.class);
			assertThat(context).doesNotHaveBean(SpanAspect.class);
		});
	}

	@Test
	void shouldNotSupplyAspectBeansIfPropertyIsDisabled() {
		this.contextRunner.withUserConfiguration(TracerConfiguration.class, PropagatorConfiguration.class)
			.withPropertyValues("management.observations.annotations.enabled=false")
			.run((context) -> {
				assertThat(context).doesNotHaveBean(DefaultNewSpanParser.class);
				assertThat(context).doesNotHaveBean(ImperativeMethodInvocationProcessor.class);
				assertThat(context).doesNotHaveBean(SpanAspect.class);
			});
	}

	@Test
	void shouldNotSupplyBeansIfAspectjIsMissing() {
		this.contextRunner.withUserConfiguration(TracerConfiguration.class)
			.withClassLoader(new FilteredClassLoader(Advice.class))
			.run((context) -> {
				assertThat(context).doesNotHaveBean(DefaultNewSpanParser.class);
				assertThat(context).doesNotHaveBean(ImperativeMethodInvocationProcessor.class);
				assertThat(context).doesNotHaveBean(SpanAspect.class);
			});
	}

	@Test
	void shouldNotSupplyBeansIfPropagatorIsMissing() {
		this.contextRunner.withUserConfiguration(TracerConfiguration.class).run((context) -> {
			assertThat(context).doesNotHaveBean(PropagatingSenderTracingObservationHandler.class);
			assertThat(context).doesNotHaveBean(PropagatingReceiverTracingObservationHandler.class);

			assertThat(context).hasSingleBean(DefaultNewSpanParser.class);
			assertThat(context).hasSingleBean(ImperativeMethodInvocationProcessor.class);
			assertThat(context).hasSingleBean(SpanAspect.class);
		});
	}

	@Test
	void shouldConfigureSpanTagAnnotationHandler() {
		this.contextRunner.withUserConfiguration(TracerConfiguration.class, SpanTagAnnotationHandlerConfiguration.class)
			.run((context) -> {
				assertThat(context).hasSingleBean(DefaultNewSpanParser.class);
				assertThat(context).hasSingleBean(SpanAspect.class);
				assertThat(context.getBean(ImperativeMethodInvocationProcessor.class)).hasFieldOrPropertyWithValue(
						"spanTagAnnotationHandler", context.getBean(SpanTagAnnotationHandler.class));
			});
	}

	@Test
	void shouldCreateTracingAndMeterObservationHandlerGroupWhenHasTracing() {
		this.contextRunner.withUserConfiguration(TracerConfiguration.class).run((context) -> {
			assertThat(context).hasSingleBean(ObservationHandlerGroup.class);
			ObservationHandlerGroup group = context.getBean(ObservationHandlerGroup.class);
			assertThat(group).isInstanceOf(TracingAndMeterObservationHandlerGroup.class);
			assertThat(group.isMember(mock(ObservationHandler.class))).isFalse();
			assertThat(group.isMember(mock(TracingObservationHandler.class))).isTrue();
			assertThat(group.isMember(mock(MeterObservationHandler.class))).isTrue();
		});
	}

	@Test
	void shouldCreateTracingObservationHandlerGroupWhenMetricsIsNotOnClassPath() {
		this.contextRunner.withUserConfiguration(TracerConfiguration.class)
			.withClassLoader(new FilteredClassLoader("io.micrometer.core"))
			.run((context) -> {
				assertThat(context).hasSingleBean(ObservationHandlerGroup.class);
				ObservationHandlerGroup group = context.getBean(ObservationHandlerGroup.class);
				assertThat(group).isNotInstanceOf(TracingAndMeterObservationHandlerGroup.class);
				assertThat(group.isMember(mock(ObservationHandler.class))).isFalse();
				assertThat(group.isMember(mock(TracingObservationHandler.class))).isTrue();
			});
	}

	@Configuration(proxyBeanMethods = false)
	private static final class TracerConfiguration {

		@Bean
		Tracer tracer() {
			return mock(Tracer.class);
		}

	}

	@Configuration(proxyBeanMethods = false)
	private static final class PropagatorConfiguration {

		@Bean
		Propagator propagator() {
			return mock(Propagator.class);
		}

	}

	@Configuration(proxyBeanMethods = false)
	private static final class CustomConfiguration {

		@Bean
		DefaultTracingObservationHandler customDefaultTracingObservationHandler() {
			return mock(DefaultTracingObservationHandler.class);
		}

		@Bean
		PropagatingReceiverTracingObservationHandler<?> customPropagatingReceiverTracingObservationHandler() {
			return mock(PropagatingReceiverTracingObservationHandler.class);
		}

		@Bean
		PropagatingSenderTracingObservationHandler<?> customPropagatingSenderTracingObservationHandler() {
			return mock(PropagatingSenderTracingObservationHandler.class);
		}

		@Bean
		DefaultNewSpanParser customDefaultNewSpanParser() {
			return new DefaultNewSpanParser();
		}

		@Bean
		ImperativeMethodInvocationProcessor customImperativeMethodInvocationProcessor(NewSpanParser newSpanParser,
				Tracer tracer) {
			return new ImperativeMethodInvocationProcessor(newSpanParser, tracer);
		}

		@Bean
		SpanAspect customSpanAspect(MethodInvocationProcessor methodInvocationProcessor) {
			return new SpanAspect(methodInvocationProcessor);
		}

		@Bean
		SpanTagAnnotationHandler customSpanTagAnnotationHandler() {
			return new SpanTagAnnotationHandler((aClass) -> mock(ValueResolver.class),
					(aClass) -> mock(ValueExpressionResolver.class));
		}

	}

	@Configuration(proxyBeanMethods = false)
	private static final class SpanTagAnnotationHandlerConfiguration {

		@Bean
		SpanTagAnnotationHandler spanTagAnnotationHandler() {
			return new SpanTagAnnotationHandler((valueResolverClass) -> mock(ValueResolver.class),
					(valueExpressionResolverClass) -> mock(ValueExpressionResolver.class));
		}

	}

}

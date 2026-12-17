/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.micrometer.tracing.opentelemetry.autoconfigure;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanContext;
import io.opentelemetry.api.trace.propagation.W3CTraceContextPropagator;
import io.opentelemetry.context.Context;
import io.opentelemetry.context.ContextKey;
import io.opentelemetry.context.propagation.TextMapGetter;
import io.opentelemetry.context.propagation.TextMapPropagator;
import io.opentelemetry.context.propagation.TextMapSetter;
import io.opentelemetry.extension.trace.propagation.B3Propagator;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.InOrder;
import org.mockito.Mockito;

import org.springframework.boot.micrometer.tracing.autoconfigure.TracingProperties.Propagation;
import org.springframework.boot.micrometer.tracing.autoconfigure.TracingProperties.Propagation.PropagationType;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link CompositeTextMapPropagator}.
 *
 * @author Moritz Halbritter
 * @author Scott Frederick
 */
class CompositeTextMapPropagatorTests {

	private static final String TRACE_ID = "463ac35c9f6413ad48485a3953bb6124";

	private static final String SPAN_ID = "a2fb4a1d1a96d312";

	private ContextKeyRegistry contextKeyRegistry;

	@BeforeEach
	void setUp() {
		this.contextKeyRegistry = new ContextKeyRegistry();
	}

	@Test
	void collectsAllFields() {
		CompositeTextMapPropagator propagator = new CompositeTextMapPropagator(List.of(field("a")), List.of(field("b")),
				field("c"));
		assertThat(propagator.fields()).containsExactly("a", "b", "c");
	}

	@Test
	void injectAllFields() {
		CompositeTextMapPropagator propagator = new CompositeTextMapPropagator(List.of(field("a"), field("b")),
				Collections.emptyList(), null);
		TextMapSetter<Object> setter = setter();
		Object carrier = carrier();
		propagator.inject(context(), carrier, setter);
		InOrder inOrder = Mockito.inOrder(setter);
		inOrder.verify(setter).set(carrier, "a", "a-value");
		inOrder.verify(setter).set(carrier, "b", "b-value");
	}

	@Test
	void extractWithoutBaggagePropagator() {
		CompositeTextMapPropagator propagator = new CompositeTextMapPropagator(Collections.emptyList(),
				List.of(field("a"), field("b")), null);
		Context context = context();
		Map<String, String> carrier = Map.of("a", "a-value", "b", "b-value");
		context = propagator.extract(context, carrier, new MapTextMapGetter());
		Object a = context.get(getObjectContextKey("a"));
		assertThat(a).isEqualTo("a-value");
		Object b = context.get(getObjectContextKey("b"));
		assertThat(b).isNull();
	}

	@Test
	void extractWithBaggagePropagator() {
		CompositeTextMapPropagator propagator = new CompositeTextMapPropagator(Collections.emptyList(),
				List.of(field("a"), field("b")), field("c"));
		Context context = context();
		Map<String, String> carrier = Map.of("a", "a-value", "b", "b-value", "c", "c-value");
		context = propagator.extract(context, carrier, new MapTextMapGetter());
		Object c = context.get(getObjectContextKey("c"));
		assertThat(c).isEqualTo("c-value");
	}

	@Test
	void createMapsInjectorsAndExtractors() {
		Propagation properties = new Propagation();
		properties.setProduce(List.of(PropagationType.W3C));
		properties.setConsume(List.of(PropagationType.B3));
		CompositeTextMapPropagator propagator = (CompositeTextMapPropagator) CompositeTextMapPropagator
			.create(properties, null);
		assertThat(propagator.getInjectors()).hasExactlyElementsOfTypes(W3CTraceContextPropagator.class);
		assertThat(propagator.getExtractors()).hasExactlyElementsOfTypes(B3Propagator.class);
	}

	@Test
	void extractWhenConsumingBothB3FormatsLooksUpB3HeadersOnce() {
		Propagation properties = new Propagation();
		properties.setConsume(List.of(PropagationType.W3C, PropagationType.B3, PropagationType.B3_MULTI));
		TextMapPropagator propagator = CompositeTextMapPropagator.create(properties, null);
		RecordingMapTextMapGetter getter = new RecordingMapTextMapGetter();
		Context context = propagator.extract(Context.root(), Collections.emptyMap(), getter);
		assertThat(context).isSameAs(Context.root());
		assertThat(getter.lookups).containsOnlyOnce("b3", "X-B3-TraceId");
		assertThat(propagator.fields()).containsAll(B3Propagator.injectingSingleHeader().fields())
			.containsAll(B3Propagator.injectingMultiHeaders().fields());
	}

	@ParameterizedTest
	@EnumSource(names = { "B3", "B3_MULTI" })
	void createWhenConsumingOneB3FormatExtractsBothB3Formats(PropagationType type) {
		Propagation properties = new Propagation();
		properties.setConsume(List.of(type));
		TextMapPropagator propagator = CompositeTextMapPropagator.create(properties, null);
		assertExtractsB3(propagator, Map.of("b3", TRACE_ID + "-" + SPAN_ID + "-1"));
		assertExtractsB3(propagator, Map.of("X-B3-TraceId", TRACE_ID, "X-B3-SpanId", SPAN_ID, "X-B3-Sampled", "1"));
	}

	private void assertExtractsB3(TextMapPropagator propagator, Map<String, String> carrier) {
		Context context = propagator.extract(Context.root(), carrier, new MapTextMapGetter());
		SpanContext spanContext = Span.fromContext(context).getSpanContext();
		assertThat(spanContext.getTraceId()).isEqualTo(TRACE_ID);
		assertThat(spanContext.getSpanId()).isEqualTo(SPAN_ID);
	}

	private DummyTextMapPropagator field(String field) {
		return new DummyTextMapPropagator(field, this.contextKeyRegistry);
	}

	private ContextKey<Object> getObjectContextKey(String name) {
		return this.contextKeyRegistry.get(name);
	}

	@SuppressWarnings("unchecked")
	private static <T> TextMapSetter<T> setter() {
		return Mockito.mock(TextMapSetter.class);
	}

	private static Object carrier() {
		return new Object();
	}

	private static Context context() {
		return Context.current();
	}

	private static final class ContextKeyRegistry {

		private final Map<String, ContextKey<Object>> contextKeys = new HashMap<>();

		private ContextKey<Object> get(String name) {
			return this.contextKeys.computeIfAbsent(name, (ignore) -> ContextKey.named(name));
		}

	}

	private static final class MapTextMapGetter implements TextMapGetter<Map<String, String>> {

		@Override
		public @Nullable String get(@Nullable Map<String, String> carrier, String key) {
			if (carrier == null) {
				return null;
			}
			return carrier.get(key);
		}

	}

	private static final class RecordingMapTextMapGetter implements TextMapGetter<Map<String, String>> {

		private final List<String> lookups = new ArrayList<>();

		@Override
		public @Nullable String get(@Nullable Map<String, String> carrier, String key) {
			this.lookups.add(key);
			return (carrier != null) ? carrier.get(key) : null;
		}

	}

	private static final class DummyTextMapPropagator implements TextMapPropagator {

		private final String field;

		private final ContextKeyRegistry contextKeyRegistry;

		private DummyTextMapPropagator(String field, ContextKeyRegistry contextKeyRegistry) {
			this.field = field;
			this.contextKeyRegistry = contextKeyRegistry;
		}

		@Override
		public Collection<String> fields() {
			return List.of(this.field);
		}

		@Override
		public <C> void inject(Context context, @Nullable C carrier, TextMapSetter<C> setter) {
			setter.set(carrier, this.field, this.field + "-value");
		}

		@Override
		public <C> Context extract(Context context, @Nullable C carrier, TextMapGetter<C> getter) {
			String value = getter.get(carrier, this.field);
			if (value != null) {
				return context.with(this.contextKeyRegistry.get(this.field), value);
			}
			return context;
		}

	}

}

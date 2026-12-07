/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.micrometer.observation.autoconfigure;

import java.lang.reflect.Method;
import java.util.List;

import io.micrometer.observation.Observation;
import io.micrometer.observation.Observation.Context;
import io.micrometer.observation.ObservationHandler;
import io.micrometer.observation.ObservationHandler.FirstMatchingCompositeObservationHandler;
import io.micrometer.observation.ObservationRegistry.ObservationConfig;
import org.junit.jupiter.api.Test;

import org.springframework.util.ReflectionUtils;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link ObservationHandlerGroups}.
 *
 * @author Moritz Halbritter
 */
class ObservationHandlerGroupsTests {

	private static final ObservationHandlerGroup GROUP_A = ObservationHandlerGroup.of(ObservationHandlerA.class);

	private static final ObservationHandlerGroup GROUP_B = ObservationHandlerGroup.of(ObservationHandlerB.class);

	@Test
	void shouldGroupCategoriesIntoFirstMatchingHandlerAndRespectCategoryOrder() {
		ObservationHandlerGroups grouping = new ObservationHandlerGroups(List.of(GROUP_A, GROUP_B));
		ObservationConfig config = new ObservationConfig();
		ObservationHandlerA handlerA1 = new ObservationHandlerA("a1");
		ObservationHandlerA handlerA2 = new ObservationHandlerA("a2");
		ObservationHandlerB handlerB1 = new ObservationHandlerB("b1");
		ObservationHandlerB handlerB2 = new ObservationHandlerB("b2");
		grouping.register(config, List.of(handlerB1, handlerB2, handlerA1, handlerA2));
		List<ObservationHandler<?>> handlers = getObservationHandlers(config);
		assertThat(handlers).hasSize(2);
		// Category A is first
		assertThat(handlers.get(0)).isInstanceOf(FirstMatchingCompositeObservationHandler.class);
		FirstMatchingCompositeObservationHandler firstMatching0 = (FirstMatchingCompositeObservationHandler) handlers
			.get(0);
		assertThat(firstMatching0.getHandlers()).containsExactly(handlerA1, handlerA2);
		// Category B is second
		assertThat(handlers.get(1)).isInstanceOf(FirstMatchingCompositeObservationHandler.class);
		FirstMatchingCompositeObservationHandler firstMatching1 = (FirstMatchingCompositeObservationHandler) handlers
			.get(1);
		assertThat(firstMatching1.getHandlers()).containsExactly(handlerB1, handlerB2);
	}

	@Test
	void uncategorizedHandlersShouldBeOrderedAfterCategories() {
		ObservationHandlerGroups grouping = new ObservationHandlerGroups(List.of(GROUP_A));
		ObservationConfig config = new ObservationConfig();
		ObservationHandlerA handlerA1 = new ObservationHandlerA("a1");
		ObservationHandlerA handlerA2 = new ObservationHandlerA("a2");
		ObservationHandlerB handlerB1 = new ObservationHandlerB("b1");
		grouping.register(config, List.of(handlerB1, handlerA1, handlerA2));
		List<ObservationHandler<?>> handlers = getObservationHandlers(config);
		assertThat(handlers).hasSize(2);
		// Category A is first
		assertThat(handlers.get(0)).isInstanceOf(FirstMatchingCompositeObservationHandler.class);
		FirstMatchingCompositeObservationHandler firstMatching0 = (FirstMatchingCompositeObservationHandler) handlers
			.get(0);
		// Uncategorized handlers follow
		assertThat(firstMatching0.getHandlers()).containsExactly(handlerA1, handlerA2);
		assertThat(handlers.get(1)).isEqualTo(handlerB1);
	}

	@SuppressWarnings("unchecked")
	private static List<ObservationHandler<?>> getObservationHandlers(ObservationConfig config) {
		Method method = ReflectionUtils.findMethod(ObservationConfig.class, "getObservationHandlers");
		assertThat(method).isNotNull();
		ReflectionUtils.makeAccessible(method);
		List<ObservationHandler<?>> observationHandlers = (List<ObservationHandler<?>>) ReflectionUtils
			.invokeMethod(method, config);
		assertThat(observationHandlers).isNotNull();
		return observationHandlers;
	}

	private static class NamedObservationHandler implements ObservationHandler<Observation.Context> {

		private final String name;

		NamedObservationHandler(String name) {
			this.name = name;
		}

		@Override
		public boolean supportsContext(Context context) {
			return true;
		}

		@Override
		public String toString() {
			return getClass().getSimpleName() + "{name='" + this.name + "'}";
		}

	}

	private static class ObservationHandlerA extends NamedObservationHandler {

		ObservationHandlerA(String name) {
			super(name);
		}

	}

	private static class ObservationHandlerB extends NamedObservationHandler {

		ObservationHandlerB(String name) {
			super(name);
		}

	}

}

/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.actuate.endpoint.annotation;

import java.lang.reflect.Method;
import java.util.Locale;

import org.junit.jupiter.api.Test;

import org.springframework.boot.actuate.endpoint.OperationType;
import org.springframework.boot.actuate.endpoint.Producible;
import org.springframework.core.annotation.AnnotationAttributes;
import org.springframework.util.MimeType;
import org.springframework.util.ReflectionUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

/**
 * Tests for {@link DiscoveredOperationMethod}.
 *
 * @author Phillip Webb
 */
class DiscoveredOperationMethodTests {

	@Test
	@SuppressWarnings("NullAway") // Test null check
	void createWhenAnnotationAttributesIsNullShouldThrowException() {
		Method method = getMethod();
		assertThatIllegalArgumentException()
			.isThrownBy(() -> new DiscoveredOperationMethod(method, OperationType.READ, null))
			.withMessageContaining("'annotationAttributes' must not be null");
	}

	@Test
	void getProducesMediaTypesShouldReturnMediaTypes() {
		Method method = getMethod();
		AnnotationAttributes annotationAttributes = new AnnotationAttributes();
		String[] produces = { "application/json" };
		annotationAttributes.put("produces", produces);
		annotationAttributes.put("producesFrom", Producible.class);
		DiscoveredOperationMethod discovered = new DiscoveredOperationMethod(method, OperationType.READ,
				annotationAttributes);
		assertThat(discovered.getProducesMediaTypes()).containsExactly("application/json");
	}

	@Test
	void getProducesMediaTypesWhenProducesFromShouldReturnMediaTypes() {
		Method method = getMethod();
		AnnotationAttributes annotationAttributes = new AnnotationAttributes();
		annotationAttributes.put("produces", new String[0]);
		annotationAttributes.put("producesFrom", ExampleProducible.class);
		DiscoveredOperationMethod discovered = new DiscoveredOperationMethod(method, OperationType.READ,
				annotationAttributes);
		assertThat(discovered.getProducesMediaTypes()).containsExactly("one/*", "two/*", "three/*");
	}

	private Method getMethod() {
		Method method = ReflectionUtils.findMethod(getClass(), "example");
		assertThat(method).isNotNull();
		return method;
	}

	void example() {
	}

	enum ExampleProducible implements Producible<ExampleProducible> {

		ONE, TWO, THREE;

		@Override
		public MimeType getProducedMimeType() {
			return new MimeType(toString().toLowerCase(Locale.ROOT));
		}

	}

}

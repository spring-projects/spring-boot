/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.testcontainers.context;

import java.lang.reflect.Field;

import org.jspecify.annotations.Nullable;
import org.testcontainers.containers.Container;

import org.springframework.beans.factory.support.RootBeanDefinition;
import org.springframework.boot.testcontainers.beans.TestcontainerBeanDefinition;
import org.springframework.core.annotation.MergedAnnotations;

/**
 * {@link RootBeanDefinition} used for testcontainer bean definitions.
 *
 * @author Phillip Webb
 */
class TestcontainerFieldBeanDefinition extends RootBeanDefinition implements TestcontainerBeanDefinition {

	static final String FIELD_ATTRIBUTE = TestcontainerFieldBeanDefinition.class.getName() + ".field";

	private final @Nullable String containerImageName;

	private final MergedAnnotations annotations;

	TestcontainerFieldBeanDefinition(Field field, Container<?> container, @Nullable String containerImageName) {
		this.containerImageName = containerImageName;
		this.annotations = MergedAnnotations.from(field);
		this.setBeanClass(container.getClass());
		setInstanceSupplier(() -> container);
		setRole(ROLE_INFRASTRUCTURE);
		setAttribute(FIELD_ATTRIBUTE, field);
	}

	@Override
	public @Nullable String getContainerImageName() {
		return this.containerImageName;
	}

	@Override
	public MergedAnnotations getAnnotations() {
		return this.annotations;
	}

}

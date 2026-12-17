/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.testcontainers.context;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.testcontainers.containers.ComposeContainer;
import org.testcontainers.containers.Container;
import org.testcontainers.containers.DockerComposeContainer;
import org.testcontainers.lifecycle.Startable;

import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.boot.autoconfigure.container.ContainerImageMetadata;
import org.springframework.util.Assert;
import org.springframework.util.ReflectionUtils;

/**
 * Used by {@link ImportTestcontainersRegistrar} to import {@link Container} fields.
 *
 * @author Phillip Webb
 * @author Shashwat Singh
 */
class ContainerFieldsImporter {

	Map<String, Startable> registerBeanDefinitions(BeanDefinitionRegistry registry, Class<?> definitionClass) {
		Map<String, Startable> importedContainers = new HashMap<>();
		for (Field field : getContainerFields(definitionClass)) {
			assertValid(field);
			Object container = getContainer(field);
			String beanName = generateBeanName(field);
			if (container instanceof Startable startable) {
				importedContainers.put(beanName, startable);
			}
			registerBeanDefinition(registry, field, container, beanName);
		}
		return importedContainers;
	}

	private List<Field> getContainerFields(Class<?> containersClass) {
		List<Field> containerFields = new ArrayList<>();
		ReflectionUtils.doWithFields(containersClass, containerFields::add, this::isContainerField);
		return List.copyOf(containerFields);
	}

	private boolean isContainerField(Field candidate) {
		Class<?> type = candidate.getType();
		return Container.class.isAssignableFrom(type) || ComposeContainer.class.isAssignableFrom(type)
				|| DockerComposeContainer.class.isAssignableFrom(type);
	}

	private void assertValid(Field field) {
		Assert.state(Modifier.isStatic(field.getModifiers()),
				() -> "Container field '" + field.getName() + "' must be static");
	}

	private Object getContainer(Field field) {
		ReflectionUtils.makeAccessible(field);
		Object container = ReflectionUtils.getField(field, null);
		Assert.state(container != null, () -> "Container field '" + field.getName() + "' must not have a null value");
		return container;
	}

	private void registerBeanDefinition(BeanDefinitionRegistry registry, Field field, Object container,
			String beanName) {
		TestcontainerFieldBeanDefinition beanDefinition = new TestcontainerFieldBeanDefinition(field, container);
		new ContainerImageMetadata(beanDefinition.getContainerImageName()).addTo(beanDefinition);
		registry.registerBeanDefinition(beanName, beanDefinition);
	}

	private String generateBeanName(Field field) {
		return "importTestContainer.%s.%s".formatted(field.getDeclaringClass().getName(), field.getName());
	}

}

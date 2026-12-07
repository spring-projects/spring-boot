/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.testcontainers.service.connection;

import java.util.function.Supplier;

import org.testcontainers.containers.Container;

import org.springframework.boot.origin.Origin;
import org.springframework.core.annotation.MergedAnnotation;

/**
 * Factory for tests to create a {@link ContainerConnectionSource}.
 *
 * @author Phillip Webb
 */
public final class TestContainerConnectionSource {

	private TestContainerConnectionSource() {
	}

	public static <C extends Container<?>> ContainerConnectionSource<C> create(String beanNameSuffix, Origin origin,
			Class<C> containerType, String containerImageName, MergedAnnotation<ServiceConnection> annotation,
			Supplier<C> containerSupplier) {
		return new ContainerConnectionSource<>(beanNameSuffix, origin, containerType, containerImageName, annotation,
				containerSupplier, null, null);
	}

}

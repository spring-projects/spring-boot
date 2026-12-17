/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.testcontainers.service.connection;

import java.util.Set;
import java.util.function.Supplier;

import org.jspecify.annotations.Nullable;
import org.testcontainers.containers.Container;

import org.springframework.boot.origin.Origin;
import org.springframework.core.annotation.MergedAnnotation;
import org.springframework.core.annotation.MergedAnnotations;

/**
 * Passed to {@link ContainerConnectionDetailsFactory} to provide details of the
 * {@link ServiceConnection @ServiceConnection} annotated {@link Container} that provides
 * the service.
 *
 * @param <C> the generic container type
 * @author Moritz Halbritter
 * @author Andy Wilkinson
 * @author Phillip Webb
 * @author Shashwat Singh
 * @since 3.1.0
 * @see ContainerConnectionDetailsFactory
 */
public final class ContainerConnectionSource<C extends Container<?>> extends AbstractContainerConnectionSource<C> {

	ContainerConnectionSource(String beanNameSuffix, Origin origin, Class<C> containerType,
			@Nullable String containerImageName, MergedAnnotation<ServiceConnection> annotation,
			Supplier<C> containerSupplier, @Nullable SslBundleSource sslBundleSource,
			@Nullable MergedAnnotations annotations) {
		this(beanNameSuffix, origin, containerType, containerImageName, annotation.synthesize(), containerSupplier,
				sslBundleSource, annotations);
	}

	ContainerConnectionSource(String beanNameSuffix, Origin origin, Class<?> containerType,
			@Nullable String containerImageName, ServiceConnection annotation, Supplier<C> containerSupplier,
			@Nullable SslBundleSource sslBundleSource, @Nullable MergedAnnotations annotations) {
		super(beanNameSuffix, origin, containerType, containerImageName, annotation, containerSupplier, sslBundleSource,
				annotations);
	}

	/**
	 * Return if this source accepts the given connection.
	 * @param requiredConnectionName the required connection name or {@code null}
	 * @param requiredContainerType the required container type
	 * @param requiredConnectionDetailsType the required connection details type
	 * @return if the connection is accepted by this source
	 * @since 3.4.0
	 */
	@Override
	public boolean accepts(@Nullable String requiredConnectionName, Class<?> requiredContainerType,
			Class<?> requiredConnectionDetailsType) {
		return super.accepts(requiredConnectionName, requiredContainerType, requiredConnectionDetailsType);
	}

	/**
	 * Returns the requested connection details types.
	 * @return the requested connection details types.
	 * @since 4.1.0
	 */
	@Override
	public Set<Class<?>> getConnectionDetailsTypes() {
		return super.getConnectionDetailsTypes();
	}

}

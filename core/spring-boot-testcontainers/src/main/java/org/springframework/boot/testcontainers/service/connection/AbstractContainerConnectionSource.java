/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.testcontainers.service.connection;

import java.lang.annotation.Annotation;
import java.util.Set;
import java.util.function.Supplier;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.jspecify.annotations.Nullable;
import org.testcontainers.containers.Container;
import org.testcontainers.lifecycle.Startable;
import org.testcontainers.utility.DockerImageName;

import org.springframework.boot.origin.Origin;
import org.springframework.boot.origin.OriginProvider;
import org.springframework.core.annotation.MergedAnnotations;
import org.springframework.core.log.LogMessage;
import org.springframework.util.StringUtils;

/**
 * Common metadata used to register connection details for Testcontainers.
 *
 * @param <C> the type of the container or Compose environment
 * @author Moritz Halbritter
 * @author Andy Wilkinson
 * @author Phillip Webb
 * @author Shashwat Singh
 */
abstract class AbstractContainerConnectionSource<C> implements OriginProvider {

	private static final Log logger = LogFactory.getLog(ContainerConnectionSource.class);

	private final String beanNameSuffix;

	private final Origin origin;

	private final Class<?> containerType;

	private final @Nullable String containerImageName;

	private final @Nullable String connectionName;

	private final Set<Class<?>> connectionDetailsTypes;

	private final Supplier<C> containerSupplier;

	private final @Nullable SslBundleSource sslBundleSource;

	private final @Nullable MergedAnnotations annotations;

	AbstractContainerConnectionSource(String beanNameSuffix, Origin origin, Class<?> containerType,
			@Nullable String containerImageName, ServiceConnection annotation, Supplier<C> containerSupplier,
			@Nullable SslBundleSource sslBundleSource, @Nullable MergedAnnotations annotations) {
		this.beanNameSuffix = beanNameSuffix;
		this.origin = origin;
		this.containerType = containerType;
		this.containerImageName = containerImageName;
		this.connectionName = getOrDeduceConnectionName(annotation.name(), containerImageName);
		this.connectionDetailsTypes = Set.of(annotation.type());
		this.containerSupplier = containerSupplier;
		this.sslBundleSource = sslBundleSource;
		this.annotations = annotations;
	}

	static AbstractContainerConnectionSource<?> create(String beanNameSuffix, Origin origin, Class<?> containerType,
			@Nullable String containerImageName, ServiceConnection annotation, Supplier<?> containerSupplier,
			@Nullable SslBundleSource sslBundleSource, @Nullable MergedAnnotations annotations) {
		if (Container.class.isAssignableFrom(containerType)) {
			return new ContainerConnectionSource<>(beanNameSuffix, origin, containerType, containerImageName,
					annotation, () -> (Container<?>) containerSupplier.get(), sslBundleSource, annotations);
		}
		return new ComposeContainerConnectionSource(beanNameSuffix, origin, containerType, annotation,
				() -> (Startable) containerSupplier.get(), sslBundleSource, annotations);
	}

	private static @Nullable String getOrDeduceConnectionName(@Nullable String connectionName,
			@Nullable String containerImageName) {
		if (StringUtils.hasText(connectionName)) {
			return connectionName;
		}
		if (StringUtils.hasText(containerImageName)) {
			DockerImageName imageName = DockerImageName.parse(containerImageName);
			imageName.assertValid();
			return imageName.getRepository();
		}
		return null;
	}

	boolean accepts(@Nullable String requiredConnectionName, Class<?> requiredContainerType,
			Class<?> requiredConnectionDetailsType) {
		if (StringUtils.hasText(requiredConnectionName)
				&& !requiredConnectionName.equalsIgnoreCase(this.connectionName)) {
			logger.trace(LogMessage
				.of(() -> "%s not accepted as source connection name '%s' does not match required connection name '%s'"
					.formatted(this, this.connectionName, requiredConnectionName)));
			return false;
		}
		if (!requiredContainerType.isAssignableFrom(this.containerType)) {
			logger.trace(LogMessage.of(() -> "%s not accepted as source container type %s is not assignable from %s"
				.formatted(this, this.containerType.getName(), requiredContainerType.getName())));
			return false;
		}
		if (!this.connectionDetailsTypes.isEmpty() && this.connectionDetailsTypes.stream()
			.noneMatch((candidate) -> candidate.isAssignableFrom(requiredConnectionDetailsType))) {
			logger.trace(LogMessage
				.of(() -> "%s not accepted as source connection details types %s has no element assignable from %s"
					.formatted(this, this.connectionDetailsTypes.stream().map(Class::getName).toList(),
							requiredConnectionDetailsType.getName())));
			return false;
		}
		logger.trace(
				LogMessage.of(() -> "%s accepted for connection name '%s' container type %s, connection details type %s"
					.formatted(this, requiredConnectionName, requiredContainerType.getName(),
							requiredConnectionDetailsType.getName())));
		return true;
	}

	String getBeanNameSuffix() {
		return this.beanNameSuffix;
	}

	@Override
	public Origin getOrigin() {
		return this.origin;
	}

	@Nullable String getContainerImageName() {
		return this.containerImageName;
	}

	@Nullable String getConnectionName() {
		return this.connectionName;
	}

	Supplier<C> getContainerSupplier() {
		return this.containerSupplier;
	}

	Set<Class<?>> getConnectionDetailsTypes() {
		return this.connectionDetailsTypes;
	}

	@Nullable SslBundleSource getSslBundleSource() {
		return this.sslBundleSource;
	}

	boolean hasAnnotation(Class<? extends Annotation> annotationType) {
		if (this.annotations == null) {
			return false;
		}
		return this.annotations.isPresent(annotationType);
	}

	@Override
	public String toString() {
		return "@ServiceConnection source for %s".formatted(this.origin);
	}

}

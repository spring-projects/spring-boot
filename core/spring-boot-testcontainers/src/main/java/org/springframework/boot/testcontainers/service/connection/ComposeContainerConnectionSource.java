/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.testcontainers.service.connection;

import java.util.function.Supplier;

import org.jspecify.annotations.Nullable;
import org.testcontainers.containers.ComposeContainer;
import org.testcontainers.containers.DockerComposeContainer;
import org.testcontainers.lifecycle.Startable;

import org.springframework.boot.autoconfigure.service.connection.ConnectionDetails;
import org.springframework.boot.autoconfigure.service.connection.ConnectionDetailsFactory;
import org.springframework.boot.origin.Origin;
import org.springframework.core.annotation.MergedAnnotations;

/**
 * Source for a {@link ConnectionDetailsFactory} backed by a Testcontainers Compose
 * environment. Service addresses can be obtained once the environment is running.
 *
 * @author Shashwat Singh
 * @since 4.3.0
 */
public final class ComposeContainerConnectionSource extends AbstractContainerConnectionSource<Startable> {

	ComposeContainerConnectionSource(String beanNameSuffix, Origin origin, Class<?> containerType,
			ServiceConnection annotation, Supplier<Startable> containerSupplier,
			@Nullable SslBundleSource sslBundleSource, @Nullable MergedAnnotations annotations) {
		super(beanNameSuffix, origin, containerType, null, annotation, containerSupplier, sslBundleSource, annotations);
	}

	/**
	 * Return whether the annotated source accepts the given connection.
	 * @param connectionName the required connection name, or {@code null} to match any
	 * name
	 * @param connectionDetailsType the type of connection details provided by the factory
	 * @return whether the source accepts the connection
	 */
	public boolean accepts(@Nullable String connectionName, Class<? extends ConnectionDetails> connectionDetailsType) {
		return accepts(connectionName, Startable.class, connectionDetailsType);
	}

	/**
	 * Return the host of an exposed service.
	 * @param serviceName the name of the Compose service
	 * @param servicePort the port exposed by the service
	 * @return the host through which the service can be reached
	 */
	public String getServiceHost(String serviceName, int servicePort) {
		Startable container = getContainerSupplier().get();
		return (container instanceof ComposeContainer compose) ? compose.getServiceHost(serviceName, servicePort)
				: ((DockerComposeContainer<?>) container).getServiceHost(serviceName, servicePort);
	}

	/**
	 * Return the mapped port of an exposed service.
	 * @param serviceName the name of the Compose service
	 * @param servicePort the port exposed by the service
	 * @return the port through which the service can be reached
	 */
	public int getServicePort(String serviceName, int servicePort) {
		Startable container = getContainerSupplier().get();
		return (container instanceof ComposeContainer compose) ? compose.getServicePort(serviceName, servicePort)
				: ((DockerComposeContainer<?>) container).getServicePort(serviceName, servicePort);
	}

}

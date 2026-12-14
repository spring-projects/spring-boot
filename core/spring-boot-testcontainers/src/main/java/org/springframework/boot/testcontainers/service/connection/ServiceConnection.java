/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.testcontainers.service.connection;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.testcontainers.containers.Container;
import org.testcontainers.utility.DockerImageName;

import org.springframework.boot.autoconfigure.service.connection.ConnectionDetails;
import org.springframework.context.annotation.Bean;
import org.springframework.core.annotation.AliasFor;

/**
 * Indicates that a field or method provides a {@link ContainerConnectionSource} or
 * {@link ComposeContainerConnectionSource} for a service connection.
 * <p>
 * If the underlying connection supports SSL, the {@link PemKeyStore @PemKeyStore},
 * {@link PemTrustStore @PemTrustStore}, {@link JksKeyStore @JksKeyStore},
 * {@link JksTrustStore @JksTrustStore}, {@link Ssl @Ssl} annotations may be used to
 * provide additional configuration.
 *
 * @author Moritz Halbritter
 * @author Andy Wilkinson
 * @author Phillip Webb
 * @since 3.1.0
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ ElementType.FIELD, ElementType.METHOD, ElementType.ANNOTATION_TYPE })
public @interface ServiceConnection {

	/**
	 * The name of the service being connected to. Container names are used to determine
	 * the connection details that should be created when a technology-specific
	 * {@link Container} subclass is not available.
	 * <p>
	 * If not specified, and if the {@link Container} instance is available, the
	 * {@link DockerImageName#getRepository() repository} part of the
	 * {@link Container#getDockerImageName() docker image name} will be used. Note that
	 * {@link Container} instances are <em>not</em> available early enough when the
	 * container is defined as a {@link Bean @Bean} method. All
	 * {@link ServiceConnection @ServiceConnection} {@link Bean @Bean} methods that need
	 * to match on the connection name <em>must</em> declare this attribute.
	 * <p>
	 * This attribute is an alias for {@link #name()}.
	 * @return the name of the service
	 * @see #name()
	 */
	@AliasFor("name")
	String value() default "";

	/**
	 * The name of the service being connected to. Container names are used to determine
	 * the connection details that should be created when a technology-specific
	 * {@link Container} subclass is not available.
	 * <p>
	 * If not specified, and if the {@link Container} instance is available, the
	 * {@link DockerImageName#getRepository() repository} part of the
	 * {@link Container#getDockerImageName() docker image name} will be used. Note that
	 * {@link Container} instances are <em>not</em> available early enough when the
	 * container is defined as a {@link Bean @Bean} method. All
	 * {@link ServiceConnection @ServiceConnection} {@link Bean @Bean} methods that need
	 * to match on the connection name <em>must</em> declare this attribute.
	 * <p>
	 * This attribute is an alias for {@link #value()}.
	 * @return the name of the service
	 * @see #value()
	 */
	@AliasFor("value")
	String name() default "";

	/**
	 * A restriction to types of {@link ConnectionDetails} that can be created from this
	 * connection. The default value does not restrict the types that can be created.
	 * @return the connection detail types that can be created to establish the connection
	 */
	Class<? extends ConnectionDetails>[] type() default {};

}

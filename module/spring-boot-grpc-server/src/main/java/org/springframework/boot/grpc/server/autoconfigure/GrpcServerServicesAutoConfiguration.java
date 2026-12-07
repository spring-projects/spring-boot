/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.grpc.server.autoconfigure;

import io.grpc.BindableService;
import io.grpc.protobuf.services.ProtoReflectionServiceV1;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.grpc.server.GrpcServerFactory;

/**
 * {@link EnableAutoConfiguration Auto-configuration} for gRPC server services.
 *
 * @author Haris Zujo
 * @author Dave Syer
 * @author Chris Bono
 * @author Andrey Litvitski
 * @since 4.1.0
 */
@AutoConfiguration(before = GrpcServerAutoConfiguration.class)
@ConditionalOnClass({ GrpcServerFactory.class, io.grpc.Grpc.class })
@ConditionalOnBooleanProperty(name = "spring.grpc.server.enabled", matchIfMissing = true)
public final class GrpcServerServicesAutoConfiguration {

	@Configuration(proxyBeanMethods = false)
	@ConditionalOnClass(ProtoReflectionServiceV1.class)
	@ConditionalOnBean(BindableService.class)
	@ConditionalOnBooleanProperty(name = "spring.grpc.server.reflection.enabled", matchIfMissing = true)
	static class GrpcServerReflectionServiceConfiguration {

		@Bean
		BindableService grpcServerReflectionService() {
			return ProtoReflectionServiceV1.newInstance();
		}

	}

}

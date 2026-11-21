/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.grpc.client.autoconfigure;

import io.grpc.inprocess.InProcessChannelBuilder;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.grpc.client.ClientInterceptorFilter;
import org.springframework.grpc.client.ClientInterceptorsConfigurer;
import org.springframework.grpc.client.InProcessGrpcChannelFactory;

/**
 * {@link Configuration @Configuration} for an in-process gRPC client.
 *
 * @author Chris Bono
 * @author Phillip Webb
 * @author WooSeung Kim
 */
@Configuration(proxyBeanMethods = false)
@ConditionalOnClass(InProcessChannelBuilder.class)
@ConditionalOnMissingBean(InProcessGrpcChannelFactory.class)
@ConditionalOnGrpcClientChannelFactoryEnabled
@ConditionalOnProperty(name = "spring.grpc.client.inprocess.enabled", havingValue = "true", matchIfMissing = true)
class InProcessGrpcClientConfiguration {

	@Bean
	InProcessGrpcChannelFactory inProcessGrpcChannelFactory(Environment environment, GrpcClientProperties properties,
			GrpcChannelBuilderCustomizers grpcChannelBuilderCustomizers,
			ClientInterceptorsConfigurer interceptorsConfigurer,
			ObjectProvider<ClientInterceptorFilter> interceptorFilter,
			ObjectProvider<GrpcChannelFactoryCustomizer> channelFactoryCustomizers) {
		InProcessGrpcChannelFactory factory = new InProcessGrpcChannelFactory(
				grpcChannelBuilderCustomizers.forFactory(), interceptorsConfigurer);
		interceptorFilter.ifAvailable(factory::setInterceptorFilter);
		PropertiesVirtualTargets virtualTargets = new PropertiesVirtualTargets(environment, properties);
		factory.setVirtualTargets(
				(target) -> target.startsWith("in-process:") ? target : virtualTargets.getTarget(target));
		channelFactoryCustomizers.orderedStream().forEach((customizer) -> customizer.customize(factory));
		return factory;
	}

}

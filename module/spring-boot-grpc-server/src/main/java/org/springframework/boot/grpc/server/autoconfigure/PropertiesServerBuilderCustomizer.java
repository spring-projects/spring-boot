/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.grpc.server.autoconfigure;

import java.time.Duration;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import io.grpc.ServerBuilder;

import org.springframework.boot.context.properties.PropertyMapper;
import org.springframework.boot.grpc.server.autoconfigure.GrpcServerProperties.Inbound;
import org.springframework.boot.grpc.server.autoconfigure.GrpcServerProperties.Keepalive;
import org.springframework.grpc.server.ServerBuilderCustomizer;
import org.springframework.util.Assert;
import org.springframework.util.ClassUtils;
import org.springframework.util.unit.DataSize;

/**
 * {@link ServerBuilderCustomizer} that maps {@link GrpcServerProperties} to a
 * {@link ServerBuilder}.
 *
 * @param <T> the type of server builder
 * @param properties the properties to map
 * @author Chris Bono
 * @author Phillip Webb
 * @author Amal Saidhanov
 */
record PropertiesServerBuilderCustomizer<T extends ServerBuilder<T>>(
		GrpcServerProperties properties) implements ServerBuilderCustomizer<T> {

	@Override
	public void customize(T builder) {
		mapInboundProperties(this.properties.getInbound(), builder);
		if (supportsKeepAliveProperties(builder)) {
			mapKeepaliveProperties(this.properties.getKeepalive(), builder);
		}
	}

	private void mapInboundProperties(Inbound properties, T builder) {
		PropertyMapper map = PropertyMapper.get();
		map.from(properties.getMessage()::getMaxSize).asInt(this::maxSize).to(builder::maxInboundMessageSize);
		map.from(properties.getMetadata()::getMaxSize).asInt(this::maxSize).to(builder::maxInboundMetadataSize);
	}

	private void mapKeepaliveProperties(Keepalive properties, T builder) {
		PropertyMapper map = PropertyMapper.get();
		map.from(properties::getTime).to(durationProperty(builder::keepAliveTime));
		map.from(properties::getTimeout).to(durationProperty(builder::keepAliveTimeout));
		map.from(properties.getConnection()::getMaxIdleTime).to(durationProperty(builder::maxConnectionIdle));
		map.from(properties.getConnection()::getMaxAge).to(durationProperty(builder::maxConnectionAge));
		map.from(properties.getConnection()::getGracePeriod).to(durationProperty(builder::maxConnectionAgeGrace));
		map.from(properties.getPermit()::getTime).to(durationProperty(builder::permitKeepAliveTime));
		map.from(properties.getPermit()::isWithoutCalls).to(builder::permitKeepAliveWithoutCalls);
	}

	private Consumer<Duration> durationProperty(BiConsumer<Long, TimeUnit> setter) {
		return (duration) -> setter.accept(duration.toNanos(), TimeUnit.NANOSECONDS);
	}

	private int maxSize(DataSize maxSize) {
		long bytes = maxSize.toBytes();
		Assert.state(bytes >= 0 || bytes == -1, () -> "Unsupported max size value " + maxSize);
		return (bytes >= 0 && bytes <= Integer.MAX_VALUE) ? (int) bytes : Integer.MAX_VALUE;
	}

	private boolean supportsKeepAliveProperties(T builder) {
		return !isInstance("io.grpc.inprocess.InProcessServerBuilder", builder)
				&& !isInstance("io.grpc.servlet.jakarta.ServletServerBuilder", builder);
	}

	private boolean isInstance(String className, T builder) {
		try {
			return ClassUtils.forName(className, builder.getClass().getClassLoader()).isInstance(builder);
		}
		catch (ClassNotFoundException | LinkageError ex) {
			return false;
		}
	}

}

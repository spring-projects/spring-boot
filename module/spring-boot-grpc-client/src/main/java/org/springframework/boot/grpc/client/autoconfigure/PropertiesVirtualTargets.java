/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.grpc.client.autoconfigure;

import org.springframework.boot.grpc.client.autoconfigure.GrpcClientProperties.Channel;
import org.springframework.core.env.PropertyResolver;
import org.springframework.grpc.client.VirtualTargets;

/**
 * {@link VirtualTargets} supporting named channels from {@link GrpcClientProperties} and
 * directly specified targets (which may include property placeholders).
 *
 * @param propertyResolver the property resolver
 * @param properties the client properties
 * @author Chris Bono
 * @author Phillip Webb
 */
record PropertiesVirtualTargets(PropertyResolver propertyResolver,
		GrpcClientProperties properties) implements VirtualTargets {

	@Override
	public String getTarget(String target) {
		Channel channel = this.properties.getChannel().get(target);
		if (channel != null) {
			return clean(this.propertyResolver.resolvePlaceholders(channel.getTarget()));
		}
		if ("default".equals(target)) {
			return clean(Channel.DEFAULT_TARGET);
		}
		target = this.propertyResolver.resolvePlaceholders(target);
		if (target.contains(":/") || target.startsWith("unix:")) {
			return clean(target);
		}
		return target;
	}

	private String clean(String target) {
		if (target.startsWith("static:") || target.startsWith("tcp:")) {
			String withoutScheme = target.substring(target.indexOf(":") + 1);
			return withoutScheme.replaceFirst("/*", "");
		}
		return target;
	}

}

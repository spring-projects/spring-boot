/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.context.properties.scan.valid.a;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Condition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.context.annotation.Conditional;
import org.springframework.context.annotation.Profile;
import org.springframework.core.type.AnnotatedTypeMetadata;

/**
 * @author Madhura Bhave
 */
public class AScanConfiguration {

	@ConfigurationProperties("a")
	static class AProperties {

	}

	@Profile("test")
	@ConfigurationProperties("profile")
	static class MyProfileProperties {

	}

	@Conditional(TestResourceCondition.class)
	@ConfigurationProperties("resource")
	static class MyResourceProperties {

	}

	static class TestResourceCondition implements Condition {

		@Override
		public boolean matches(ConditionContext context, AnnotatedTypeMetadata metadata) {
			return context.getResourceLoader().getResource("test").exists();
		}

	}

}

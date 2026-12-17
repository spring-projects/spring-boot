/*
 * Copyright 2012-present the original author or authors.
 */

package org.springframework.boot.autoconfigureprocessor;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Alternative to Spring Boot's {@code @ManagementContextConfiguration} for testing
 * (removes the need for a dependency on the real annotation).
 *
 * @author Manthan Sharma
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface TestManagementContextConfiguration {

	Type value() default Type.ANY;

	enum Type {

		ANY, SAME, CHILD

	}

}

/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.configurationsample;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Alternative to Spring Boot's {@code @ControllerEndpoint} for testing (removes the need
 * for a dependency on the real annotation).
 *
 * @author Andy Wilkinson
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface TestControllerEndpoint {

	String id() default "";

	@Deprecated
	boolean enableByDefault() default true;

	TestAccess defaultAccess() default TestAccess.UNRESTRICTED;

}

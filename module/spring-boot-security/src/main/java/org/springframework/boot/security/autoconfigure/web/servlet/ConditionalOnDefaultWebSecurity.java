/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.security.autoconfigure.web.servlet;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.context.annotation.Conditional;

/**
 * {@link Conditional @Conditional} that only matches when web security is available and
 * the user has not defined their own configuration.
 *
 * @author Phillip Webb
 * @since 4.0.0
 * @deprecated since 4.1.2 in favor of {@link ConditionalOnDefaultServletWebSecurity}
 */
@Target({ ElementType.TYPE, ElementType.METHOD })
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Conditional(DefaultServletWebSecurityCondition.class)
@Deprecated(since = "4.1.2", forRemoval = true)
public @interface ConditionalOnDefaultWebSecurity {

}

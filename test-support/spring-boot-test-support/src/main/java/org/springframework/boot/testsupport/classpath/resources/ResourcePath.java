/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.testsupport.classpath.resources;

import java.io.File;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.nio.file.Path;

/**
 * Annotation that indicates that the path of a resource should be injected. Supported on
 * parameters of type:
 *
 * <ul>
 * <li>{@link File}</li>
 * <li>{@link Path}</li>
 * <li>{@link String}</li>
 * </ul>
 *
 * @author Andy Wilkinson
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.PARAMETER)
public @interface ResourcePath {

	/**
	 * The name of the resource whose path should be injected.
	 * @return the resource name
	 */
	String value();

}

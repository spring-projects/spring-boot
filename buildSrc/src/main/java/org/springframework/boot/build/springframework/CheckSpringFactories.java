/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build.springframework;

import org.gradle.api.Task;

/**
 * {@link Task} that checks {@code META-INF/spring.factories}.
 *
 * @author Andy Wilkinson
 */
public abstract class CheckSpringFactories extends CheckFactoriesFile {

	public CheckSpringFactories() {
		super("META-INF/spring.factories");
	}

}

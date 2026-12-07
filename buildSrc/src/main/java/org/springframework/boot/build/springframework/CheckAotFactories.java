/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build.springframework;

import org.gradle.api.Task;

/**
 * {@link Task} that checks {@code META-INF/spring/aot.factories}.
 *
 * @author Andy Wilkinson
 */
public abstract class CheckAotFactories extends CheckFactoriesFile {

	public CheckAotFactories() {
		super("META-INF/spring/aot.factories");
	}

}

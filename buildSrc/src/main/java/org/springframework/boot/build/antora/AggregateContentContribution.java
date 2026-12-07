/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build.antora;

import org.gradle.api.Project;

/**
 * A contribution of aggregate content.
 *
 * @author Andy Wilkinson
 */
class AggregateContentContribution extends ConsumableContentContribution {

	protected AggregateContentContribution(Project project, String name) {
		super(project, "aggregate", name);
	}

}

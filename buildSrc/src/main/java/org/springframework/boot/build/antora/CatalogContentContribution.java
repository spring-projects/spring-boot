/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build.antora;

import org.gradle.api.Project;

/**
 * A contribution of catalog content.
 *
 * @author Andy Wilkinson
 */
class CatalogContentContribution extends ConsumableContentContribution {

	CatalogContentContribution(Project project, String name) {
		super(project, "catalog", name);
	}

}

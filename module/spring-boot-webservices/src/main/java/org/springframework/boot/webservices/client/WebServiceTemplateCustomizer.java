/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.webservices.client;

import org.springframework.ws.client.core.WebServiceTemplate;

/**
 * Callback interface that can be used to customize a {@link WebServiceTemplate}.
 *
 * @author Dmytro Nosan
 * @since 2.1.0
 */
@FunctionalInterface
public interface WebServiceTemplateCustomizer {

	/**
	 * Callback to customize a {@link WebServiceTemplate} instance.
	 * @param webServiceTemplate the template to customize
	 */
	void customize(WebServiceTemplate webServiceTemplate);

}

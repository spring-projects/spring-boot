/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.http.client.autoconfigure;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * {@link ConfigurationProperties @ConfigurationProperties} to configure the defaults used
 * for all imperative and reactive HTTP clients.
 *
 * @author Phillip Webb
 * @since 4.0.0
 */
@ConfigurationProperties("spring.http.clients")
public class HttpClientsProperties extends HttpClientSettingsProperties {

}

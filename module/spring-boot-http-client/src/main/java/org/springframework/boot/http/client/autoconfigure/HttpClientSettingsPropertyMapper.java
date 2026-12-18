/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.http.client.autoconfigure;

import org.jspecify.annotations.Nullable;

import org.springframework.boot.context.properties.PropertyMapper;
import org.springframework.boot.http.client.HttpClientSettings;
import org.springframework.boot.ssl.SslBundle;
import org.springframework.boot.ssl.SslBundles;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

/**
 * Utility that can be used to map {@link HttpClientSettingsProperties} to
 * {@link HttpClientSettings}.
 *
 * @author Phillip Webb
 * @since 4.0.0
 */
public class HttpClientSettingsPropertyMapper {

	private final @Nullable SslBundles sslBundles;

	private final HttpClientSettings settings;

	public HttpClientSettingsPropertyMapper(@Nullable SslBundles sslBundles, @Nullable HttpClientSettings settings) {
		this.sslBundles = sslBundles;
		this.settings = (settings != null) ? settings : HttpClientSettings.defaults();
	}

	public HttpClientSettings map(@Nullable HttpClientSettingsProperties properties) {
		HttpClientSettings settings = this.settings;
		if (properties != null) {
			PropertyMapper map = PropertyMapper.get();
			settings = map.from(properties::getRedirects).to(settings, HttpClientSettings::withRedirects);
			settings = map.from(properties::getConnectTimeout).to(settings, HttpClientSettings::withConnectTimeout);
			settings = map.from(properties::getReadTimeout).to(settings, HttpClientSettings::withReadTimeout);
			settings = map.from(properties::getCookieHandling).to(settings, HttpClientSettings::withCookieHandling);
			settings = mapSsl(properties.getSsl(), settings);
		}
		return settings;
	}

	private HttpClientSettings mapSsl(HttpClientSettingsProperties.Ssl ssl, HttpClientSettings settings) {
		if (ssl.isEnabled()) {
			return settings.withSslBundle(getSslBundle(ssl.getBundle()));
		}
		if (ssl.explicitlyDisabled()) {
			return settings.withSslBundle(null);
		}
		return settings;
	}

	private SslBundle getSslBundle(@Nullable String name) {
		if (!StringUtils.hasText(name)) {
			return SslBundle.systemDefault();
		}
		Assert.state(this.sslBundles != null, "No 'sslBundles' available");
		return this.sslBundles.getBundle(name);
	}

}

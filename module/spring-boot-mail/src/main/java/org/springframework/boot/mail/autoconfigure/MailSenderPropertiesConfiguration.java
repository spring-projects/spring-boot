/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.mail.autoconfigure;

import java.util.Map;
import java.util.Properties;

import org.jspecify.annotations.Nullable;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.AnyNestedCondition;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.mail.autoconfigure.MailProperties.Ssl;
import org.springframework.boot.mail.autoconfigure.MailSenderPropertiesConfiguration.MailSenderPropertiesCondition;
import org.springframework.boot.ssl.SslBundle;
import org.springframework.boot.ssl.SslBundles;
import org.springframework.boot.ssl.SslOptions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Conditional;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.MailSender;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

/**
 * Auto-configure a {@link MailSender} based on properties configuration.
 *
 * @author Oliver Gierke
 * @author Eddú Meléndez
 * @author Stephane Nicoll
 * @author Van Vo
 */
@Configuration(proxyBeanMethods = false)
@Conditional(MailSenderPropertiesCondition.class)
class MailSenderPropertiesConfiguration {

	@Bean
	@ConditionalOnMissingBean(MailConnectionDetails.class)
	PropertiesMailConnectionDetails mailConnectionDetails(MailProperties properties) {
		return new PropertiesMailConnectionDetails(properties);
	}

	@Bean
	@ConditionalOnMissingBean(JavaMailSender.class)
	JavaMailSenderImpl mailSender(MailProperties properties, MailConnectionDetails connectionDetails,
			ObjectProvider<SslBundles> sslBundles) {
		JavaMailSenderImpl sender = new JavaMailSenderImpl();
		sender.setHost(connectionDetails.getHost());
		sender.setPort(connectionDetails.getPort());
		sender.setUsername(connectionDetails.getUsername());
		sender.setPassword(connectionDetails.getPassword());
		applyProperties(properties, sender, sslBundles.getIfAvailable());
		return sender;
	}

	private void applyProperties(MailProperties properties, JavaMailSenderImpl sender,
			@Nullable SslBundles sslBundles) {
		sender.setProtocol(properties.getProtocol());
		if (properties.getDefaultEncoding() != null) {
			sender.setDefaultEncoding(properties.getDefaultEncoding().name());
		}
		Properties javaMailProperties = asProperties(properties.getProperties());
		String protocol = properties.getProtocol();
		protocol = (!StringUtils.hasLength(protocol)) ? "smtp" : protocol;
		Ssl ssl = properties.getSsl();
		if (ssl.isEnabled() || StringUtils.hasLength(ssl.getBundle())) {
			if (ssl.isVerifyHostname()) {
				javaMailProperties.setProperty("mail." + protocol + ".ssl.checkserveridentity", "true");
			}
			if (ssl.isEnabled()) {
				javaMailProperties.setProperty("mail." + protocol + ".ssl.enable", "true");
			}
			if (StringUtils.hasLength(ssl.getBundle())) {
				Assert.state(sslBundles != null, "'sslBundles' must not be null");
				SslBundle sslBundle = sslBundles.getBundle(ssl.getBundle());
				javaMailProperties.put("mail." + protocol + ".ssl.socketFactory",
						sslBundle.createSslContext().getSocketFactory());
				SslOptions options = sslBundle.getOptions();
				String[] enabledProtocols = options.getEnabledProtocols();
				if (enabledProtocols != null) {
					javaMailProperties.setProperty("mail." + protocol + ".ssl.protocols",
							String.join(" ", enabledProtocols));
				}
				String[] ciphers = options.getCiphers();
				if (ciphers != null) {
					javaMailProperties.setProperty("mail." + protocol + ".ssl.ciphersuites", String.join(" ", ciphers));
				}
			}
		}
		if (!javaMailProperties.isEmpty()) {
			sender.setJavaMailProperties(javaMailProperties);
		}
	}

	private Properties asProperties(Map<String, String> source) {
		Properties properties = new Properties();
		properties.putAll(source);
		return properties;
	}

	static class MailSenderPropertiesCondition extends AnyNestedCondition {

		MailSenderPropertiesCondition() {
			super(ConfigurationPhase.REGISTER_BEAN);
		}

		@ConditionalOnProperty("spring.mail.host")
		static class HostProperty {

		}

		@ConditionalOnBean(MailConnectionDetails.class)
		static class ConnectionDetailsBean {

		}

	}

}

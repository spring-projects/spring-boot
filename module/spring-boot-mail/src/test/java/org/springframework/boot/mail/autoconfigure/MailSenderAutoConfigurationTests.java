/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.mail.autoconfigure;

import java.util.Properties;

import javax.naming.Context;
import javax.net.ssl.SSLSocketFactory;

import jakarta.mail.Session;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.BeanCreationException;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.jndi.JndiPropertiesHidingClassLoader;
import org.springframework.boot.autoconfigure.jndi.TestableInitialContextFactory;
import org.springframework.boot.autoconfigure.ssl.SslAutoConfiguration;
import org.springframework.boot.test.context.FilteredClassLoader;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.testsupport.classpath.resources.WithPackageResources;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.MailSender;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;

/**
 * Tests for {@link MailSenderAutoConfiguration}.
 *
 * @author Stephane Nicoll
 * @author Eddú Meléndez
 * @author Van Vo
 */
class MailSenderAutoConfigurationTests {

	private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
		.withConfiguration(AutoConfigurations.of(MailSenderAutoConfiguration.class,
				MailSenderValidatorAutoConfiguration.class, SslAutoConfiguration.class));

	private ClassLoader threadContextClassLoader;

	private String initialContextFactory;

	@BeforeEach
	void setupJndi() {
		this.initialContextFactory = System.getProperty(Context.INITIAL_CONTEXT_FACTORY);
		System.setProperty(Context.INITIAL_CONTEXT_FACTORY, TestableInitialContextFactory.class.getName());
		this.threadContextClassLoader = Thread.currentThread().getContextClassLoader();
		Thread.currentThread()
			.setContextClassLoader(new JndiPropertiesHidingClassLoader(Thread.currentThread().getContextClassLoader()));
	}

	@AfterEach
	void close() {
		TestableInitialContextFactory.clearAll();
		if (this.initialContextFactory != null) {
			System.setProperty(Context.INITIAL_CONTEXT_FACTORY, this.initialContextFactory);
		}
		else {
			System.clearProperty(Context.INITIAL_CONTEXT_FACTORY);
		}
		Thread.currentThread().setContextClassLoader(this.threadContextClassLoader);
	}

	@Test
	void smtpHostSet() {
		String host = "192.168.1.234";
		this.contextRunner.withPropertyValues("spring.mail.host:" + host).run((context) -> {
			assertThat(context).hasSingleBean(JavaMailSenderImpl.class);
			JavaMailSenderImpl mailSender = context.getBean(JavaMailSenderImpl.class);
			assertThat(mailSender.getHost()).isEqualTo(host);
			assertThat(mailSender.getPort()).isEqualTo(JavaMailSenderImpl.DEFAULT_PORT);
			assertThat(mailSender.getProtocol()).isEqualTo(JavaMailSenderImpl.DEFAULT_PROTOCOL);
		});
	}

	@Test
	void smtpHostWithSettings() {
		String host = "192.168.1.234";
		this.contextRunner
			.withPropertyValues("spring.mail.host:" + host, "spring.mail.port:42", "spring.mail.username:john",
					"spring.mail.password:secret", "spring.mail.default-encoding:US-ASCII",
					"spring.mail.protocol:smtps")
			.run((context) -> {
				assertThat(context).hasSingleBean(JavaMailSenderImpl.class);
				JavaMailSenderImpl mailSender = context.getBean(JavaMailSenderImpl.class);
				assertThat(mailSender.getHost()).isEqualTo(host);
				assertThat(mailSender.getPort()).isEqualTo(42);
				assertThat(mailSender.getUsername()).isEqualTo("john");
				assertThat(mailSender.getPassword()).isEqualTo("secret");
				assertThat(mailSender.getDefaultEncoding()).isEqualTo("US-ASCII");
				assertThat(mailSender.getProtocol()).isEqualTo("smtps");
			});
	}

	@Test
	void smtpHostWithJavaMailProperties() {
		this.contextRunner
			.withPropertyValues("spring.mail.host:localhost", "spring.mail.properties.mail.smtp.auth:true")
			.run((context) -> {
				assertThat(context).hasSingleBean(JavaMailSenderImpl.class);
				JavaMailSenderImpl mailSender = context.getBean(JavaMailSenderImpl.class);
				assertThat(mailSender.getJavaMailProperties()).containsEntry("mail.smtp.auth", "true");
			});
	}

	@Test
	void smtpHostNotSet() {
		this.contextRunner.run((context) -> assertThat(context).doesNotHaveBean(MailSender.class));
	}

	@Test
	void connectionDetailsWithoutHostProperty() {
		this.contextRunner.withUserConfiguration(MailConnectionDetailsConfiguration.class).run((context) -> {
			assertThat(context).hasSingleBean(JavaMailSenderImpl.class).hasSingleBean(MailConnectionDetails.class);
			JavaMailSenderImpl sender = context.getBean(JavaMailSenderImpl.class);
			assertThat(sender.getHost()).isEqualTo("mail.example.com");
			assertThat(sender.getPort()).isEqualTo(1025);
			assertThat(sender.getUsername()).isEqualTo("user");
			assertThat(sender.getPassword()).isEqualTo("password");
		});
	}

	@Test
	void connectionDetailsTakePrecedenceOverProperties() {
		this.contextRunner.withUserConfiguration(MailConnectionDetailsConfiguration.class)
			.withPropertyValues("spring.mail.host:other.example.com", "spring.mail.port:25",
					"spring.mail.username:other-user", "spring.mail.password:other-password",
					"spring.mail.protocol:smtps", "spring.mail.default-encoding:US-ASCII",
					"spring.mail.ssl.enabled:true", "spring.mail.properties.mail.smtps.timeout:1000")
			.run((context) -> {
				assertThat(context).hasSingleBean(MailConnectionDetails.class);
				JavaMailSenderImpl sender = context.getBean(JavaMailSenderImpl.class);
				assertThat(sender.getHost()).isEqualTo("mail.example.com");
				assertThat(sender.getPort()).isEqualTo(1025);
				assertThat(sender.getUsername()).isEqualTo("user");
				assertThat(sender.getPassword()).isEqualTo("password");
				assertThat(sender.getProtocol()).isEqualTo("smtps");
				assertThat(sender.getDefaultEncoding()).isEqualTo("US-ASCII");
				assertThat(sender.getJavaMailProperties()).containsEntry("mail.smtps.timeout", "1000")
					.containsEntry("mail.smtps.ssl.enable", "true");
			});
	}

	@Test
	void connectionDetailsWithoutCredentialsTakePrecedenceOverProperties() {
		this.contextRunner.withBean(MailConnectionDetails.class, () -> new MailConnectionDetails() {

			@Override
			public String getHost() {
				return "mail.example.com";
			}

			@Override
			public int getPort() {
				return 1025;
			}

		})
			.withPropertyValues("spring.mail.username:other-user", "spring.mail.password:other-password")
			.run((context) -> {
				JavaMailSenderImpl sender = context.getBean(JavaMailSenderImpl.class);
				assertThat(sender.getUsername()).isNull();
				assertThat(sender.getPassword()).isNull();
			});
	}

	@Test
	void mailSenderBacksOffWithConnectionDetails() {
		this.contextRunner
			.withUserConfiguration(ManualMailConfiguration.class, MailConnectionDetailsConfiguration.class)
			.run((context) -> {
				assertThat(context).hasSingleBean(JavaMailSender.class);
				JavaMailSenderImpl sender = context.getBean(JavaMailSenderImpl.class);
				assertThat(sender.getHost()).isNull();
				assertThat(sender.getPort()).isEqualTo(JavaMailSenderImpl.DEFAULT_PORT);
			});
	}

	@Test
	void smtpHostWithoutTestcontainers() {
		this.contextRunner
			.withClassLoader(new FilteredClassLoader("org.testcontainers", "org.springframework.boot.testcontainers"))
			.withPropertyValues("spring.mail.host:mail.example.com")
			.run((context) -> assertThat(context).hasSingleBean(JavaMailSender.class));
	}

	@Test
	void smtpsUsesProtocolDefaultPort() {
		this.contextRunner.withPropertyValues("spring.mail.host:mail.example.com", "spring.mail.protocol:smtps")
			.run((context) -> assertThat(context.getBean(JavaMailSenderImpl.class).getPort())
				.isEqualTo(JavaMailSenderImpl.DEFAULT_PORT));
	}

	@Test
	void mailSenderBackOff() {
		this.contextRunner.withUserConfiguration(ManualMailConfiguration.class)
			.withPropertyValues("spring.mail.host:smtp.acme.org", "spring.mail.username:user",
					"spring.mail.password:secret")
			.run((context) -> {
				assertThat(context).hasSingleBean(JavaMailSenderImpl.class);
				JavaMailSenderImpl mailSender = context.getBean(JavaMailSenderImpl.class);
				assertThat(mailSender.getUsername()).isNull();
				assertThat(mailSender.getPassword()).isNull();
			});
	}

	@Test
	void jndiSessionAvailable() {
		Session session = configureJndiSession("java:comp/env/foo");
		testJndiSessionLookup(session, "java:comp/env/foo");
	}

	@Test
	void jndiSessionAvailableWithResourceRef() {
		Session session = configureJndiSession("java:comp/env/foo");
		testJndiSessionLookup(session, "foo");
	}

	private void testJndiSessionLookup(Session session, String jndiName) {
		this.contextRunner.withPropertyValues("spring.mail.jndi-name:" + jndiName).run((context) -> {
			assertThat(context).hasSingleBean(Session.class);
			Session sessionBean = context.getBean(Session.class);
			assertThat(context).hasSingleBean(JavaMailSenderImpl.class);
			assertThat(sessionBean).isEqualTo(session);
			assertThat(context.getBean(JavaMailSenderImpl.class).getSession()).isEqualTo(sessionBean);
		});
	}

	@Test
	void jndiSessionIgnoredIfJndiNameNotSet() {
		configureJndiSession("foo");
		this.contextRunner.withPropertyValues("spring.mail.host:smtp.acme.org").run((context) -> {
			assertThat(context).doesNotHaveBean(Session.class);
			assertThat(context).hasSingleBean(JavaMailSenderImpl.class);
		});
	}

	@Test
	void jndiSessionNotUsedIfJndiNameNotSet() {
		configureJndiSession("foo");
		this.contextRunner.run((context) -> {
			assertThat(context).doesNotHaveBean(Session.class);
			assertThat(context).doesNotHaveBean(MailSender.class);
		});
	}

	@Test
	void jndiSessionNotAvailableWithJndiName() {
		this.contextRunner.withPropertyValues("spring.mail.jndi-name:foo").run((context) -> {
			assertThat(context).hasFailed();
			assertThat(context.getStartupFailure()).isInstanceOf(BeanCreationException.class)
				.hasMessageContaining("Unable to find Session in JNDI location foo");
		});
	}

	@Test
	void jndiSessionTakesPrecedenceOverProperties() {
		Session session = configureJndiSession("foo");
		this.contextRunner.withPropertyValues("spring.mail.jndi-name:foo", "spring.mail.host:localhost")
			.run((context) -> {
				assertThat(context).hasSingleBean(Session.class);
				Session sessionBean = context.getBean(Session.class);
				assertThat(sessionBean).isEqualTo(session);
				assertThat(context.getBean(JavaMailSenderImpl.class).getSession()).isEqualTo(sessionBean);
			});
	}

	@Test
	void jndiSessionTakesPrecedenceOverConnectionDetails() {
		Session session = configureJndiSession("foo");
		this.contextRunner.withUserConfiguration(MailConnectionDetailsConfiguration.class)
			.withPropertyValues("spring.mail.jndi-name:foo")
			.run((context) -> {
				assertThat(context).hasSingleBean(JavaMailSenderImpl.class);
				assertThat(context.getBean(JavaMailSenderImpl.class).getSession()).isSameAs(session);
				assertThat(context.getBean(JavaMailSenderImpl.class).getHost()).isNull();
			});
	}

	@Test
	void jndiNameWithoutJndiEnvironmentDoesNotCreateMailSender() {
		this.contextRunner.withSystemProperties(Context.INITIAL_CONTEXT_FACTORY + "=")
			.withPropertyValues("spring.mail.jndi-name:foo")
			.run((context) -> assertThat(context).doesNotHaveBean(MailSender.class)
				.doesNotHaveBean(MailConnectionDetails.class));
	}

	@Test
	void defaultEncodingWithProperties() {
		this.contextRunner.withPropertyValues("spring.mail.host:localhost", "spring.mail.default-encoding:UTF-16")
			.run((context) -> {
				assertThat(context).hasSingleBean(JavaMailSenderImpl.class);
				JavaMailSenderImpl mailSender = context.getBean(JavaMailSenderImpl.class);
				assertThat(mailSender.getDefaultEncoding()).isEqualTo("UTF-16");
			});
	}

	@Test
	void defaultEncodingWithJndi() {
		configureJndiSession("foo");
		this.contextRunner.withPropertyValues("spring.mail.jndi-name:foo", "spring.mail.default-encoding:UTF-16")
			.run((context) -> {
				assertThat(context).hasSingleBean(JavaMailSenderImpl.class);
				JavaMailSenderImpl mailSender = context.getBean(JavaMailSenderImpl.class);
				assertThat(mailSender.getDefaultEncoding()).isEqualTo("UTF-16");
			});
	}

	@Test
	void connectionOnStartup() {
		this.contextRunner.withUserConfiguration(MockMailConfiguration.class)
			.withPropertyValues("spring.mail.host:10.0.0.23", "spring.mail.test-connection:true")
			.run((context) -> {
				assertThat(context).hasSingleBean(JavaMailSenderImpl.class);
				JavaMailSenderImpl mailSender = context.getBean(JavaMailSenderImpl.class);
				then(mailSender).should().testConnection();
			});
	}

	@Test
	void connectionOnStartupNotCalled() {
		this.contextRunner.withUserConfiguration(MockMailConfiguration.class)
			.withPropertyValues("spring.mail.host:10.0.0.23", "spring.mail.test-connection:false")
			.run((context) -> {
				assertThat(context).hasSingleBean(JavaMailSenderImpl.class);
				JavaMailSenderImpl mailSender = context.getBean(JavaMailSenderImpl.class);
				then(mailSender).should(never()).testConnection();
			});
	}

	@Test
	@WithPackageResources("test.jks")
	void sslIsNotEnabledWhenBundleIsEmpty() {
		this.contextRunner
			.withPropertyValues("spring.mail.host:localhost", "spring.mail.ssl.bundle: ",
					"spring.ssl.bundle.jks.test-bundle.keystore.location:classpath:test.jks",
					"spring.ssl.bundle.jks.test-bundle.keystore.password:secret",
					"spring.ssl.bundle.jks.test-bundle.key.password:password")
			.run((context) -> {
				assertThat(context).hasSingleBean(JavaMailSenderImpl.class);
				JavaMailSenderImpl mailSender = context.getBean(JavaMailSenderImpl.class);
				assertThat(mailSender.getJavaMailProperties().get("mail.smtp.ssl.socketFactory")).isNull();
			});
	}

	@Test
	void smtpSslEnabled() {
		this.contextRunner.withPropertyValues("spring.mail.host:localhost", "spring.mail.ssl.enabled:true")
			.run((context) -> {
				assertThat(context).hasSingleBean(JavaMailSenderImpl.class);
				JavaMailSenderImpl mailSender = context.getBean(JavaMailSenderImpl.class);
				assertThat(mailSender.getJavaMailProperties()).containsEntry("mail.smtp.ssl.enable", "true")
					.containsEntry("mail.smtp.ssl.checkserveridentity", "true");
			});
	}

	@Test
	void smtpSslEnabledWithHostnameVerificationDisabled() {
		this.contextRunner
			.withPropertyValues("spring.mail.host:localhost", "spring.mail.ssl.enabled:true",
					"spring.mail.ssl.verify-hostname:false")
			.run((context) -> {
				assertThat(context).hasSingleBean(JavaMailSenderImpl.class);
				JavaMailSenderImpl mailSender = context.getBean(JavaMailSenderImpl.class);
				assertThat(mailSender.getJavaMailProperties()).containsEntry("mail.smtp.ssl.enable", "true")
					.doesNotContainKey("mail.smtp.ssl.checkserveridentity");
			});
	}

	@Test
	@WithPackageResources("test.jks")
	void smtpSslBundleWithHostnameVerificationDisabled() {
		this.contextRunner
			.withPropertyValues("spring.mail.host:localhost", "spring.mail.ssl.bundle:test-bundle",
					"spring.mail.ssl.verify-hostname:false",
					"spring.ssl.bundle.jks.test-bundle.keystore.location:classpath:test.jks",
					"spring.ssl.bundle.jks.test-bundle.keystore.password:secret",
					"spring.ssl.bundle.jks.test-bundle.key.password:password")
			.run((context) -> {
				assertThat(context).hasSingleBean(JavaMailSenderImpl.class);
				JavaMailSenderImpl mailSender = context.getBean(JavaMailSenderImpl.class);
				assertThat(mailSender.getJavaMailProperties()).doesNotContainKey("mail.smtp.ssl.enable")
					.doesNotContainKey("mail.smtp.ssl.checkserveridentity");
				Object property = mailSender.getJavaMailProperties().get("mail.smtp.ssl.socketFactory");
				assertThat(property).isInstanceOf(SSLSocketFactory.class);
			});
	}

	@Test
	@WithPackageResources("test.jks")
	void smtpSslBundleWithOptions() {
		this.contextRunner
			.withPropertyValues("spring.mail.host:localhost", "spring.mail.ssl.bundle:test-bundle",
					"spring.ssl.bundle.jks.test-bundle.keystore.location:classpath:test.jks",
					"spring.ssl.bundle.jks.test-bundle.keystore.password:secret",
					"spring.ssl.bundle.jks.test-bundle.key.password:password",
					"spring.ssl.bundle.jks.test-bundle.options.enabled-protocols:TLSv1.3,TLSv1.2",
					"spring.ssl.bundle.jks.test-bundle.options.ciphers:TLS_AES_256_GCM_SHA384,TLS_AES_128_GCM_SHA256")
			.run((context) -> {
				assertThat(context).hasSingleBean(JavaMailSenderImpl.class);
				JavaMailSenderImpl mailSender = context.getBean(JavaMailSenderImpl.class);
				assertThat(mailSender.getJavaMailProperties())
					.containsEntry("mail.smtp.ssl.protocols", "TLSv1.3 TLSv1.2")
					.containsEntry("mail.smtp.ssl.ciphersuites", "TLS_AES_256_GCM_SHA384 TLS_AES_128_GCM_SHA256");
			});
	}

	@Test
	@WithPackageResources("test.jks")
	void smtpSslBundleWithoutOptions() {
		this.contextRunner
			.withPropertyValues("spring.mail.host:localhost", "spring.mail.ssl.bundle:test-bundle",
					"spring.ssl.bundle.jks.test-bundle.keystore.location:classpath:test.jks",
					"spring.ssl.bundle.jks.test-bundle.keystore.password:secret",
					"spring.ssl.bundle.jks.test-bundle.key.password:password")
			.run((context) -> {
				assertThat(context).hasSingleBean(JavaMailSenderImpl.class);
				JavaMailSenderImpl mailSender = context.getBean(JavaMailSenderImpl.class);
				assertThat(mailSender.getJavaMailProperties()).doesNotContainKey("mail.smtp.ssl.protocols")
					.doesNotContainKey("mail.smtp.ssl.ciphersuites");
			});
	}

	@Test
	void smtpsSslEnabled() {
		this.contextRunner
			.withPropertyValues("spring.mail.host:localhost", "spring.mail.protocol:smtps",
					"spring.mail.ssl.enabled:true")
			.run((context) -> {
				assertThat(context).hasSingleBean(JavaMailSenderImpl.class);
				JavaMailSenderImpl mailSender = context.getBean(JavaMailSenderImpl.class);
				assertThat(mailSender.getJavaMailProperties()).containsEntry("mail.smtps.ssl.enable", "true")
					.containsEntry("mail.smtps.ssl.checkserveridentity", "true");
			});
	}

	@Test
	@WithPackageResources("test.jks")
	void smtpsSslBundle() {
		this.contextRunner
			.withPropertyValues("spring.mail.host:localhost", "spring.mail.protocol:smtps",
					"spring.mail.ssl.bundle:test-bundle",
					"spring.ssl.bundle.jks.test-bundle.keystore.location:classpath:test.jks",
					"spring.ssl.bundle.jks.test-bundle.keystore.password:secret",
					"spring.ssl.bundle.jks.test-bundle.key.password:password")
			.run((context) -> {
				assertThat(context).hasSingleBean(JavaMailSenderImpl.class);
				JavaMailSenderImpl mailSender = context.getBean(JavaMailSenderImpl.class);
				assertThat(mailSender.getJavaMailProperties()).doesNotContainKey("mail.smtps.ssl.enable")
					.containsEntry("mail.smtps.ssl.checkserveridentity", "true");
				Object property = mailSender.getJavaMailProperties().get("mail.smtps.ssl.socketFactory");
				assertThat(property).isInstanceOf(SSLSocketFactory.class);
			});
	}

	@Test
	@WithPackageResources("test.jks")
	void smtpsSslBundleWithOptions() {
		this.contextRunner
			.withPropertyValues("spring.mail.host:localhost", "spring.mail.protocol:smtps",
					"spring.mail.ssl.bundle:test-bundle",
					"spring.ssl.bundle.jks.test-bundle.keystore.location:classpath:test.jks",
					"spring.ssl.bundle.jks.test-bundle.keystore.password:secret",
					"spring.ssl.bundle.jks.test-bundle.key.password:password",
					"spring.ssl.bundle.jks.test-bundle.options.enabled-protocols:TLSv1.3",
					"spring.ssl.bundle.jks.test-bundle.options.ciphers:TLS_AES_128_GCM_SHA256")
			.run((context) -> {
				assertThat(context).hasSingleBean(JavaMailSenderImpl.class);
				JavaMailSenderImpl mailSender = context.getBean(JavaMailSenderImpl.class);
				assertThat(mailSender.getJavaMailProperties()).containsEntry("mail.smtps.ssl.protocols", "TLSv1.3")
					.containsEntry("mail.smtps.ssl.ciphersuites", "TLS_AES_128_GCM_SHA256")
					.doesNotContainKey("mail.smtp.ssl.protocols")
					.doesNotContainKey("mail.smtp.ssl.ciphersuites");
			});
	}

	private Session configureJndiSession(String name) {
		Properties properties = new Properties();
		Session session = Session.getDefaultInstance(properties);
		TestableInitialContextFactory.bind(name, session);
		return session;
	}

	@Configuration(proxyBeanMethods = false)
	static class MailConnectionDetailsConfiguration {

		@Bean
		MailConnectionDetails mailConnectionDetails() {
			return new MailConnectionDetails() {

				@Override
				public String getHost() {
					return "mail.example.com";
				}

				@Override
				public int getPort() {
					return 1025;
				}

				@Override
				public String getUsername() {
					return "user";
				}

				@Override
				public String getPassword() {
					return "password";
				}

			};
		}

	}

	@Configuration(proxyBeanMethods = false)
	static class ManualMailConfiguration {

		@Bean
		JavaMailSender customMailSender() {
			return new JavaMailSenderImpl();
		}

	}

	@Configuration(proxyBeanMethods = false)
	static class MockMailConfiguration {

		@Bean
		JavaMailSenderImpl mockMailSender() {
			return mock(JavaMailSenderImpl.class);
		}

	}

}

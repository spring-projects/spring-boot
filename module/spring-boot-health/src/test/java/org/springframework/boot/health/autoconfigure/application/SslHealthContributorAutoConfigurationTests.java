/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.health.autoconfigure.application;

import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.Test;

import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.ssl.SslAutoConfiguration;
import org.springframework.boot.health.application.SslHealthIndicator;
import org.springframework.boot.health.autoconfigure.application.SslHealthContributorAutoConfigurationTests.CustomSslInfoConfiguration.CustomSslHealthIndicator;
import org.springframework.boot.health.autoconfigure.registry.HealthContributorRegistryAutoConfiguration;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.boot.health.contributor.Status;
import org.springframework.boot.info.SslInfo;
import org.springframework.boot.info.SslInfo.CertificateChainInfo;
import org.springframework.boot.ssl.SslBundles;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.testsupport.classpath.resources.WithPackageResources;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link SslHealthContributorAutoConfiguration}.
 *
 * @author Jonatan Ivanov
 */
@WithPackageResources("test.jks")
class SslHealthContributorAutoConfigurationTests {

	private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
		.withConfiguration(AutoConfigurations.of(SslHealthContributorAutoConfiguration.class,
				HealthContributorRegistryAutoConfiguration.class, SslAutoConfiguration.class))
		.withPropertyValues("server.ssl.bundle=ssltest",
				"spring.ssl.bundle.jks.ssltest.keystore.location=classpath:test.jks");

	@Test
	void beansShouldNotBeConfigured() {
		this.contextRunner.withPropertyValues("management.health.ssl.enabled=false")
			.run((context) -> assertThat(context).doesNotHaveBean(HealthIndicator.class)
				.doesNotHaveBean(SslInfo.class));
	}

	@Test
	void beansShouldBeConfigured() {
		this.contextRunner.run((context) -> {
			assertThat(context).hasSingleBean(SslHealthIndicator.class);
			assertThat(context).hasSingleBean(SslInfo.class);
			Health health = context.getBean(SslHealthIndicator.class).health();
			assertThat(health.getStatus()).isSameAs(Status.OUT_OF_SERVICE);
			assertDetailsKeys(health);
			List<CertificateChainInfo> invalidChains = getInvalidChains(health);
			assertThat(invalidChains).hasSize(1);
			assertThat(invalidChains).first().isInstanceOf(CertificateChainInfo.class);

		});
	}

	@Test
	void beansShouldBeConfiguredWithWarningThreshold() {
		this.contextRunner.withPropertyValues("management.health.ssl.certificate-validity-warning-threshold=1d")
			.run((context) -> {
				assertThat(context).hasSingleBean(SslHealthIndicator.class);
				assertThat(context).hasSingleBean(SslInfo.class);
				assertThat(context).hasSingleBean(SslHealthIndicatorProperties.class);
				assertThat(context.getBean(SslHealthIndicatorProperties.class).getCertificateValidityWarningThreshold())
					.isEqualTo(Duration.ofDays(1));
				Health health = context.getBean(SslHealthIndicator.class).health();
				assertThat(health.getStatus()).isSameAs(Status.OUT_OF_SERVICE);
				assertDetailsKeys(health);
				List<CertificateChainInfo> invalidChains = getInvalidChains(health);
				assertThat(invalidChains).hasSize(1);
				assertThat(invalidChains).first().isInstanceOf(CertificateChainInfo.class);
			});
	}

	@Test
	void customBeansShouldBeConfigured() {
		this.contextRunner.withUserConfiguration(CustomSslInfoConfiguration.class).run((context) -> {
			assertThat(context).hasSingleBean(SslHealthIndicator.class);
			assertThat(context.getBean(SslHealthIndicator.class))
				.isSameAs(context.getBean(CustomSslHealthIndicator.class));
			assertThat(context).hasSingleBean(SslInfo.class);
			assertThat(context.getBean(SslInfo.class)).isSameAs(context.getBean("customSslInfo"));
			Health health = context.getBean(SslHealthIndicator.class).health();
			assertThat(health.getStatus()).isSameAs(Status.OUT_OF_SERVICE);
			assertDetailsKeys(health);
			List<CertificateChainInfo> invalidChains = getInvalidChains(health);
			assertThat(invalidChains).hasSize(1);
			assertThat(invalidChains).first().isInstanceOf(CertificateChainInfo.class);
		});
	}

	private static void assertDetailsKeys(Health health) {
		assertThat(health.getDetails()).containsOnlyKeys("expiringChains", "validChains", "invalidChains");
	}

	@SuppressWarnings("unchecked")
	private static List<CertificateChainInfo> getInvalidChains(Health health) {
		List<CertificateChainInfo> invalidChains = (List<CertificateChainInfo>) health.getDetails()
			.get("invalidChains");
		assertThat(invalidChains).isNotNull();
		return invalidChains;
	}

	@Configuration(proxyBeanMethods = false)
	static class CustomSslInfoConfiguration {

		@Bean
		SslHealthIndicator sslHealthIndicator(SslInfo sslInfo) {
			return new CustomSslHealthIndicator(sslInfo);
		}

		@Bean
		SslInfo customSslInfo(SslBundles sslBundles) {
			return new SslInfo(sslBundles);
		}

		static class CustomSslHealthIndicator extends SslHealthIndicator {

			CustomSslHealthIndicator(SslInfo sslInfo) {
				super(sslInfo, Duration.ofDays(7));
			}

		}

	}

}

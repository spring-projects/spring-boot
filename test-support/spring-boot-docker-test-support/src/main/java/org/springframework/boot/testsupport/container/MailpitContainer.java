/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.testsupport.container;

import org.testcontainers.containers.GenericContainer;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.utility.MountableFile;

/**
 * A {@link GenericContainer} for MailDev.
 *
 * @author Rui Figueira
 */
public class MailpitContainer extends GenericContainer<MailpitContainer> {

	private static final int DEFAULT_SMTP_PORT = 1025;

	private static final int DEFAULT_POP3_PORT = 1110;

	public MailpitContainer(DockerImageName dockerImageName) {
		super(dockerImageName);
		addExposedPorts(DEFAULT_SMTP_PORT, DEFAULT_POP3_PORT);
	}

	public int getSmtpPort() {
		return getMappedPort(DEFAULT_SMTP_PORT);
	}

	public int getPop3Port() {
		return getMappedPort(DEFAULT_POP3_PORT);
	}

	public MailpitContainer withSmtpTlsCert(MountableFile cert) {
		this.withCopyFileToContainer(cert, "/tmp/ssl/public.crt");
		this.withEnv("MP_SMTP_TLS_CERT", "/tmp/ssl/public.crt");
		return this.self();
	}

	public MailpitContainer withSmtpTlsKey(MountableFile key) {
		this.withCopyFileToContainer(key, "/tmp/ssl/private.key");
		this.withEnv("MP_SMTP_TLS_KEY", "/tmp/ssl/private.key");
		return this.self();
	}

	public MailpitContainer withSmtpRequireTls(boolean requireTls) {
		if (requireTls) {
			this.withEnv("MP_SMTP_REQUIRE_TLS", "true");
		}
		return this.self();
	}

	public MailpitContainer withSmtpRequireStarttls(boolean requireStarttls) {
		if (requireStarttls) {
			this.withEnv("MP_SMTP_REQUIRE_STARTTLS", "true");
		}
		return this.self();
	}

	public MailpitContainer withPop3Auth(String... auths) {
		this.withEnv("MP_POP3_AUTH", String.join(" ", auths));
		return this.self();
	}

}

/*
 * Copyright 2012-present the original author or authors.
 */

package smoketest.activemq;

import org.testcontainers.activemq.ActiveMQContainer;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.utility.MountableFile;

/**
 * An {@link ActiveMQContainer} for ActiveMQ with SSL configuration.
 *
 * @author Armen Petrosyan
 */
class SecureActiveMQContainer extends ActiveMQContainer {

	private static final String CONF_DIRECTORY = "/opt/apache-activemq/conf/";

	SecureActiveMQContainer(DockerImageName dockerImageName) {
		super(dockerImageName);
	}

	@Override
	public void configure() {
		super.configure();
		copyToConfDirectory("activemq.xml");
		copyToConfDirectory("test-server.p12");
		copyToConfDirectory("test-ca.p12");
	}

	private void copyToConfDirectory(String name) {
		withCopyFileToContainer(MountableFile.forClasspathResource("/ssl/" + name), CONF_DIRECTORY + name);
	}

}

/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.docs.testing.testcontainers.serviceconnections.ssl;

import com.redis.testcontainers.RedisContainer;

class SecureRedisContainer extends RedisContainer {

	SecureRedisContainer(String dockerImageName) {
		super(dockerImageName);
	}

}

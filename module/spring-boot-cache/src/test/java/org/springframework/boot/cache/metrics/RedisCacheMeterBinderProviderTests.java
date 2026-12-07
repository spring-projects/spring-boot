/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.cache.metrics;

import java.util.Collections;

import io.micrometer.core.instrument.binder.MeterBinder;
import org.junit.jupiter.api.Test;

import org.springframework.data.redis.cache.RedisCache;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link RedisCacheMeterBinderProvider}.
 *
 * @author Stephane Nicoll
 */
class RedisCacheMeterBinderProviderTests {

	@Test
	void redisCacheProvider() {
		RedisCache cache = mock(RedisCache.class);
		given(cache.getName()).willReturn("test");
		MeterBinder meterBinder = new RedisCacheMeterBinderProvider().getMeterBinder(cache, Collections.emptyList());
		assertThat(meterBinder).isInstanceOf(RedisCacheMetrics.class);
	}

}

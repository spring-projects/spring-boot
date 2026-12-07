/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.cache.autoconfigure;

import org.springframework.data.couchbase.cache.CouchbaseCacheManager;
import org.springframework.data.couchbase.cache.CouchbaseCacheManager.CouchbaseCacheManagerBuilder;

/**
 * Callback interface that can be implemented by beans wishing to customize the
 * {@link CouchbaseCacheManagerBuilder} to fine-tune its auto-configuration before it is
 * used to build the auto-configured {@link CouchbaseCacheManager}.
 *
 * @author Stephane Nicoll
 * @since 4.0.0
 */
@FunctionalInterface
public interface CouchbaseCacheManagerBuilderCustomizer {

	/**
	 * Customize the {@link CouchbaseCacheManagerBuilder}.
	 * @param builder the builder to customize
	 */
	void customize(CouchbaseCacheManagerBuilder builder);

}

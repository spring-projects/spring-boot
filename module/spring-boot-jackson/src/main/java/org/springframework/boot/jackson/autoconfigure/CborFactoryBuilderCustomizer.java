/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.jackson.autoconfigure;

import tools.jackson.dataformat.cbor.CBORFactory;
import tools.jackson.dataformat.cbor.CBORFactoryBuilder;

/**
 * Callback interface that can be implemented by beans wishing to further customize the
 * {@link CBORFactory} through {@link CBORFactoryBuilder} to fine-tune its
 * auto-configuration.
 *
 * @author Andy Wilkinson
 * @since 4.1.0
 */
@FunctionalInterface
public interface CborFactoryBuilderCustomizer {

	/**
	 * Customize the CBORFactoryBuilder.
	 * @param cborFactoryBuilder the builder to customize
	 */
	void customize(CBORFactoryBuilder cborFactoryBuilder);

}

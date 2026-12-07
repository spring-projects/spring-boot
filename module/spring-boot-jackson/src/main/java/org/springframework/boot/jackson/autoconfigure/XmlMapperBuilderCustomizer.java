/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.jackson.autoconfigure;

import tools.jackson.dataformat.cbor.CBORMapper.Builder;
import tools.jackson.dataformat.xml.XmlMapper;

/**
 * Callback interface that can be implemented by beans wishing to further customize the
 * {@link XmlMapper} through {@link Builder XmlMapper.Builder} to fine-tune its
 * auto-configuration.
 *
 * @author Andy Wilkinson
 * @since 4.0.0
 */
@FunctionalInterface
public interface XmlMapperBuilderCustomizer {

	/**
	 * Customize the XmlMapper.Builder.
	 * @param xmlMapperBuilder the builder to customize
	 */
	void customize(XmlMapper.Builder xmlMapperBuilder);

}

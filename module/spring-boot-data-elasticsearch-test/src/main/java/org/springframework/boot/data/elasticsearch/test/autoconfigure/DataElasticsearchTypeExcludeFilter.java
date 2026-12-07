/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.data.elasticsearch.test.autoconfigure;

import org.springframework.boot.context.TypeExcludeFilter;
import org.springframework.boot.test.context.filter.annotation.StandardAnnotationCustomizableTypeExcludeFilter;

/**
 * {@link TypeExcludeFilter} for {@link DataElasticsearchTest @DataElasticsearchTest}.
 *
 * @author Eddú Meléndez
 */
class DataElasticsearchTypeExcludeFilter
		extends StandardAnnotationCustomizableTypeExcludeFilter<DataElasticsearchTest> {

	DataElasticsearchTypeExcludeFilter(Class<?> testClass) {
		super(testClass);
	}

}

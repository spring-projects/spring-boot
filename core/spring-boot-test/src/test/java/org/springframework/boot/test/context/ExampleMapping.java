/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.test.context;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * Example {@link PropertyMapping @PropertyMapping} annotation for use with
 * {@link PropertyMappingTests}.
 *
 * @author Phillip Webb
 */
@Retention(RetentionPolicy.RUNTIME)
@PropertyMapping
@interface ExampleMapping {

	String exampleProperty();

}

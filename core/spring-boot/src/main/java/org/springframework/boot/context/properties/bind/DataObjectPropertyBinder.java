/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.context.properties.bind;

import org.jspecify.annotations.Nullable;

/**
 * Binder that can be used by {@link DataObjectBinder} implementations to bind the data
 * object properties.
 *
 * @author Phillip Webb
 * @author Madhura Bhave
 */
interface DataObjectPropertyBinder {

	/**
	 * Bind the given property.
	 * @param propertyName the property name (in lowercase dashed form, e.g.
	 * {@code first-name})
	 * @param target the target bindable
	 * @return the bound value or {@code null}
	 */
	@Nullable Object bindProperty(String propertyName, Bindable<?> target);

}

/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.validation.beanvalidation;

import java.lang.annotation.Annotation;

import org.springframework.core.annotation.MergedAnnotations;
import org.springframework.core.annotation.MergedAnnotations.SearchStrategy;

/**
 * {@link MethodValidationExcludeFilter} that excludes a type when a given annotation is
 * present.
 *
 * @param annotationType the annotation to check
 * @param searchStrategy the annotation search strategy
 * @author Taha Berk Amca
 */
record AnnotationMethodValidationExcludeFilter(Class<? extends Annotation> annotationType,
		SearchStrategy searchStrategy) implements MethodValidationExcludeFilter {

	@Override
	public boolean isExcluded(Class<?> type) {
		return MergedAnnotations.from(type, this.searchStrategy).isPresent(this.annotationType);
	}

}

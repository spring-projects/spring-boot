/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.test.context;

import org.springframework.core.annotation.AnnotationFilter;

/**
 * {@link AnnotationFilter} that can be registered in {@code META-INF/spring.factories} to
 * exclude custom annotations when computing the context cache key for
 * {@code @Import}-annotated test classes.
 *
 * @author Wang Yi
 * @since 4.3.0
 */
@FunctionalInterface
public interface ImportsContextCustomizerAnnotationFilter extends AnnotationFilter {

}

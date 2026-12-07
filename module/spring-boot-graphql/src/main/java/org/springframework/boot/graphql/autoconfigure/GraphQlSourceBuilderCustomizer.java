/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.graphql.autoconfigure;

import org.springframework.graphql.execution.GraphQlSource;

/**
 * Callback interface that can be implemented by beans wishing to customize properties of
 * {@link org.springframework.graphql.execution.GraphQlSource.SchemaResourceBuilder
 * Builder} to fine-tune its auto-configuration.
 *
 * @author Rossen Stoyanchev
 * @since 4.0.0
 */
@FunctionalInterface
public interface GraphQlSourceBuilderCustomizer {

	/**
	 * Customize the
	 * {@link org.springframework.graphql.execution.GraphQlSource.SchemaResourceBuilder
	 * Builder} instance.
	 * @param builder builder the builder to customize
	 */
	void customize(GraphQlSource.SchemaResourceBuilder builder);

}

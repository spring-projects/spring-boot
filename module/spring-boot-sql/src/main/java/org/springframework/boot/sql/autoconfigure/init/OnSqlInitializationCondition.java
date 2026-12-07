/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.sql.autoconfigure.init;

import org.springframework.context.annotation.Condition;

/**
 * {@link Condition} implementation for {@link ConditionalOnSqlInitialization}.
 *
 * @author Andy Wilkinson
 * @author Phillip Webb
 */
class OnSqlInitializationCondition extends OnDatabaseInitializationCondition {

	OnSqlInitializationCondition() {
		super("SQL Initialization", "spring.sql.init.mode");
	}

}

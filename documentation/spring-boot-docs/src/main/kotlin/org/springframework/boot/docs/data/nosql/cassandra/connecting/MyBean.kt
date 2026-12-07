/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.docs.data.nosql.cassandra.connecting

import org.springframework.data.cassandra.core.CassandraTemplate
import org.springframework.stereotype.Component

@Component
class MyBean(private val template: CassandraTemplate) {

	// @fold:on // ...
	fun someMethod(): Long {
		return template.count(User::class.java)
	}
	// @fold:off

}


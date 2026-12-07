/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.docs.data.nosql.elasticsearch.connectingusingspringdata

import org.springframework.stereotype.Component

@Component
class MyBean(private val template: org.springframework.data.elasticsearch.client.elc.ElasticsearchTemplate ) {

	// @fold:on // ...
	fun someMethod(id: String): Boolean {
		return template.exists(id, User::class.java)
	}
	// @fold:off

}


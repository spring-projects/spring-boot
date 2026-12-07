/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.docs.actuator.endpoints.implementingcustom

import org.springframework.boot.actuate.endpoint.annotation.Endpoint
import org.springframework.boot.actuate.endpoint.annotation.ReadOperation
import org.springframework.boot.actuate.endpoint.annotation.WriteOperation

@Endpoint(id = "custom")
@Suppress("UNUSED_PARAMETER")
class MyEndpoint {

	// tag::read[]
	@ReadOperation
	fun getData(): CustomData {
		return CustomData("test", 5)
	}
	// end::read[]

	// tag::write[]
	@WriteOperation
	fun updateData(name: String?, counter: Int) {
		// injects "test" and 42
	}
	// end::write[]
}


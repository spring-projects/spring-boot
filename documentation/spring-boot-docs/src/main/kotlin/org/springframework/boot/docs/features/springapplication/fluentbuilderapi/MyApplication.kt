/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.docs.features.springapplication.fluentbuilderapi

import org.springframework.boot.Banner
import org.springframework.boot.builder.SpringApplicationBuilder

class MyApplication {
	fun hierarchyWithDisabledBanner(args: Array<String>) {
		// tag::code[]
		SpringApplicationBuilder()
			.sources(Parent::class.java)
			.child(Application::class.java)
			.bannerMode(Banner.Mode.OFF)
			.run(*args)
		// end::code[]
	}

	internal class Parent

	internal class Application

}


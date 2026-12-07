/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.test.context

import org.springframework.boot.SpringBootConfiguration
import org.springframework.boot.runApplication

@SpringBootConfiguration(proxyBeanMethods = false)
open class KotlinApplicationWithMainThrowingException

fun main(args: Array<String>) {
	runApplication<KotlinApplicationWithMainThrowingException>(*args)
	throw IllegalStateException("ThrownFromMain")
}


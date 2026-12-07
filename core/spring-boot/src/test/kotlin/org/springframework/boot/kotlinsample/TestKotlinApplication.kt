/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.kotlinsample

import org.springframework.boot.runApplication
import org.springframework.context.annotation.Configuration

@Configuration(proxyBeanMethods = false)
open class TestKotlinApplication

fun main(args: Array<String>) {
	runApplication<TestKotlinApplication>(*args)
}


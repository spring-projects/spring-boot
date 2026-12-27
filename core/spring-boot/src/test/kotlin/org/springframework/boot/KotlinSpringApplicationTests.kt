/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

import org.springframework.aot.AotDetector
import org.springframework.context.ApplicationContextInitializer
import org.springframework.context.ConfigurableApplicationContext
import org.springframework.context.annotation.Configuration
import org.springframework.util.ReflectionUtils

/**
 * Tests for [SpringApplication] when used with Kotlin.
 *
 * @author Van Vo
 */
class KotlinSpringApplicationTests {

	@Test
	fun `main application class is enclosing class when main method is in companion object`() {
		assertThat(getMainApplicationClass(CompanionObjectApplication::class.java))
			.isEqualTo(CompanionObjectApplication::class.java)
	}

	@Test
	fun `main application class is enclosing class when main method is in named companion object`() {
		assertThat(getMainApplicationClass(NamedCompanionObjectApplication::class.java))
			.isEqualTo(NamedCompanionObjectApplication::class.java)
	}

	@Test
	fun `main application class is enclosing class when static main method is called by another main method`() {
		assertThat(getMainApplicationClass(Launcher::class.java)).isEqualTo(CompanionObjectApplication::class.java)
	}

	@Test
	fun `main application class is object when main method is in object`() {
		assertThat(getMainApplicationClass(ObjectApplication::class.java)).isEqualTo(ObjectApplication::class.java)
	}

	@Test
	// gh-32918
	fun `AOT initializer is used when main method is in companion object`() {
		System.setProperty(AotDetector.AOT_ENABLED, "true")
		try {
			run(CompanionObjectApplication::class.java) { _, context ->
				assertThat(context.getBean("test")).isEqualTo("test")
			}
		}
		finally {
			System.clearProperty(AotDetector.AOT_ENABLED)
		}
	}

	private fun getMainApplicationClass(type: Class<*>): Class<*>? {
		var mainApplicationClass: Class<*>? = null
		run(type) { application, _ -> mainApplicationClass = application.mainApplicationClass }
		return mainApplicationClass
	}

	private fun run(type: Class<*>, action: (SpringApplication, ConfigurableApplicationContext) -> Unit) {
		lateinit var application: SpringApplication
		lateinit var context: ConfigurableApplicationContext
		val hook = SpringApplicationHook {
			application = it
			object : SpringApplicationRunListener {

				override fun contextPrepared(applicationContext: ConfigurableApplicationContext) {
					context = applicationContext
				}

			}
		}
		SpringApplication.withHook(hook, Runnable { invokeStaticMain(type) })
		context.use { action(application, it) }
	}

	@Configuration(proxyBeanMethods = false)
	internal open class CompanionObjectApplication {

		companion object {

			@JvmStatic
			fun main(args: Array<String>) {
				runApplication<CompanionObjectApplication>(*args)
			}

		}

	}

	internal class CompanionObjectApplication__ApplicationContextInitializer :
			ApplicationContextInitializer<ConfigurableApplicationContext> {

		override fun initialize(applicationContext: ConfigurableApplicationContext) {
			applicationContext.beanFactory.registerSingleton("test", "test")
		}

	}

	@Configuration(proxyBeanMethods = false)
	internal open class NamedCompanionObjectApplication {

		companion object Named {

			@JvmStatic
			fun main(args: Array<String>) {
				runApplication<NamedCompanionObjectApplication>(*args)
			}

		}

	}

	@Configuration(proxyBeanMethods = false)
	internal open class ExampleConfig

	internal object ObjectApplication {

		@JvmStatic
		fun main(args: Array<String>) {
			runApplication<ExampleConfig>(*args)
		}

	}

	internal object Launcher {

		@JvmStatic
		fun main(args: Array<String>) {
			invokeStaticMain(CompanionObjectApplication::class.java)
		}

	}

	companion object {

		// Kotlin code calls the companion object directly so use reflection to call the
		// static method in the same way as the JVM
		private fun invokeStaticMain(type: Class<*>) {
			val main = ReflectionUtils.findMethod(type, "main", Array<String>::class.java)!!
			ReflectionUtils.invokeMethod(main, null, arrayOf<String>())
		}

	}

}

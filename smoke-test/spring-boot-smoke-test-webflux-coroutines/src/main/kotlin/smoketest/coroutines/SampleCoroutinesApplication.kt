/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.coroutines

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class SampleCoroutinesApplication
fun main(args: Array<String>) {
	runApplication<SampleCoroutinesApplication>(*args)

}

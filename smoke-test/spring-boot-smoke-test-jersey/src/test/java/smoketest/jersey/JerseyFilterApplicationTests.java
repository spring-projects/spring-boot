/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.jersey;

import org.springframework.test.context.TestPropertySource;

/**
 * Smoke tests for Jersey configured as a Filter.
 *
 * @author Andy Wilkinson
 */
@TestPropertySource(properties = { "spring.jersey.type=filter", "server.servlet.register-default-servlet=true" })
class JerseyFilterApplicationTests extends AbstractJerseyApplicationTests {

}

/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.testsupport.classpath.resources;

/**
 * Class to test the use of {@link WithResource} on a super-class
 *
 * @author Andy Wilkinson
 */
@WithResource(name = "on-super-class", content = "super-class content")
class WithResourceClass {

}

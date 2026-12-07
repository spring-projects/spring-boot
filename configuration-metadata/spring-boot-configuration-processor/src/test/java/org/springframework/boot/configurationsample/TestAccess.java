/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.configurationsample;

/**
 * Alternative to Spring Boot's {@code @Access} for testing (removes the need for a
 * dependency on the real annotation).
 *
 * @author Andy Wilkinson
 */
public enum TestAccess {

	NONE,

	READ_ONLY,

	UNRESTRICTED

}

/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.loader.tools;

/**
 * A specialization of {@link Layout} that repackages an existing archive by moving its
 * content to a new location.
 *
 * @author Andy Wilkinson
 * @since 1.4.0
 */
public interface RepackagingLayout extends Layout {

	/**
	 * Returns the location to which classes should be moved.
	 * @return the repackaged classes location
	 */
	String getRepackagedClassesLocation();

}

/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.loader.tools;

import java.io.IOException;

/**
 * Encapsulates information about libraries that may be packed into the archive.
 *
 * @author Phillip Webb
 * @since 1.0.0
 */
@FunctionalInterface
public interface Libraries {

	/**
	 * Represents no libraries.
	 */
	Libraries NONE = (callback) -> {
	};

	/**
	 * Iterate all relevant libraries.
	 * @param callback a callback for each relevant library.
	 * @throws IOException if the operation fails
	 */
	void doWithLibraries(LibraryCallback callback) throws IOException;

}

/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.jarmode.tools;

import java.io.File;
import java.util.Locale;

/**
 * The type of archive that is being processed.
 *
 * @author Moritz Halbritter
 */
enum ArchiveType {

	/**
	 * A jar archive.
	 */
	JAR,

	/**
	 * A war archive.
	 */
	WAR;

	private static final String WAR_EXTENSION = ".war";

	static ArchiveType of(File file) {
		return (file.getName().toLowerCase(Locale.ROOT).endsWith(WAR_EXTENSION)) ? WAR : JAR;
	}

}

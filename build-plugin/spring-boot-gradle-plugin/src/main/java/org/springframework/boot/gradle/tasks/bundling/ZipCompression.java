/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.gradle.tasks.bundling;

import java.util.zip.ZipEntry;

/**
 * An enumeration of supported compression options for an entry in a ZIP archive.
 *
 * @author Andy Wilkinson
 * @since 2.0.0
 */
public enum ZipCompression {

	/**
	 * The entry should be {@link ZipEntry#STORED} in the archive.
	 */
	STORED,

	/**
	 * The entry should be {@link ZipEntry#DEFLATED} in the archive.
	 */
	DEFLATED

}

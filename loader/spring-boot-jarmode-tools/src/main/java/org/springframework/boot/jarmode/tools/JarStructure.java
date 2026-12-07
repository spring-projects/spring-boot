/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.jarmode.tools;

import java.util.function.UnaryOperator;
import java.util.jar.Manifest;
import java.util.zip.ZipEntry;

import org.jspecify.annotations.Nullable;

/**
 * Provide information about a fat jar structure that is meant to be extracted.
 *
 * @author Stephane Nicoll
 * @author Moritz Halbritter
 */
interface JarStructure {

	/**
	 * Resolve the specified {@link ZipEntry}, return {@code null} if the entry should not
	 * be handled.
	 * @param entry the entry to handle
	 * @return the resolved {@link Entry}
	 */
	default @Nullable Entry resolve(ZipEntry entry) {
		return resolve(entry.getName());
	}

	/**
	 * Resolve the entry with the specified name, return {@code null} if the entry should
	 * not be handled.
	 * @param name the name of the entry to handle
	 * @return the resolved {@link Entry}
	 */
	@Nullable Entry resolve(String name);

	/**
	 * Create the {@link Manifest} for the launcher jar, applying the specified operator
	 * on each classpath entry.
	 * @param libraryTransformer the operator to apply on each classpath entry
	 * @return the manifest to use for the launcher jar
	 */
	Manifest createLauncherManifest(UnaryOperator<String> libraryTransformer);

	/**
	 * Return the location of the application classes.
	 * @return the location of the application classes
	 */
	String getClassesLocation();

	/**
	 * An entry to handle in the exploded structure.
	 *
	 * @param originalLocation the original location
	 * @param location the relative location
	 * @param type of the entry
	 */
	record Entry(String originalLocation, String location, Type type) {

		enum Type {

			LIBRARY, APPLICATION_CLASS_OR_RESOURCE, LOADER, META_INF, WEB_RESOURCE

		}

	}

}

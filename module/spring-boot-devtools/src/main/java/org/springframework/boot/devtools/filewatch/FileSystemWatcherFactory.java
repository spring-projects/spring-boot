/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.devtools.filewatch;

/**
 * Factory used to create new {@link FileSystemWatcher} instances.
 *
 * @author Phillip Webb
 * @since 1.3.0
 */
@FunctionalInterface
public interface FileSystemWatcherFactory {

	/**
	 * Create a new {@link FileSystemWatcher}.
	 * @return a new {@link FileSystemWatcher}
	 */
	FileSystemWatcher getFileSystemWatcher();

}

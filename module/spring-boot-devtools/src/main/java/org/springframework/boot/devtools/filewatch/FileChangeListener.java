/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.devtools.filewatch;

import java.util.Set;

/**
 * Callback interface when file changes are detected.
 *
 * @author Andy Clement
 * @author Phillip Webb
 * @since 1.3.0
 */
@FunctionalInterface
public interface FileChangeListener {

	/**
	 * Called when files have been changed.
	 * @param changeSet a set of the {@link ChangedFiles}
	 */
	void onChange(Set<ChangedFiles> changeSet);

}

/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.devtools.filewatch;

import org.jspecify.annotations.Nullable;

/**
 * Repository used by {@link FileSystemWatcher} to save file/directory snapshots across
 * restarts.
 *
 * @author Phillip Webb
 * @since 2.4.0
 */
public interface SnapshotStateRepository {

	/**
	 * A No-op {@link SnapshotStateRepository} that does not save state.
	 */
	SnapshotStateRepository NONE = new SnapshotStateRepository() {

		@Override
		public void save(Object state) {
		}

		@Override
		public @Nullable Object restore() {
			return null;
		}

	};

	/**
	 * A {@link SnapshotStateRepository} that uses a static instance to keep state across
	 * restarts.
	 */
	SnapshotStateRepository STATIC = StaticSnapshotStateRepository.INSTANCE;

	/**
	 * Save the given state in the repository.
	 * @param state the state to save
	 */
	void save(Object state);

	/**
	 * Restore any previously saved state.
	 * @return the previously saved state or {@code null}
	 */
	@Nullable Object restore();

}

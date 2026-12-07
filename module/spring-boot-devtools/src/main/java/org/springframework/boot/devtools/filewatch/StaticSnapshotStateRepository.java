/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.devtools.filewatch;

import org.jspecify.annotations.Nullable;

/**
 * {@link SnapshotStateRepository} that uses a single static instance.
 *
 * @author Phillip Webb
 */
class StaticSnapshotStateRepository implements SnapshotStateRepository {

	static final StaticSnapshotStateRepository INSTANCE = new StaticSnapshotStateRepository();

	private volatile @Nullable Object state;

	@Override
	public void save(Object state) {
		this.state = state;
	}

	@Override
	public @Nullable Object restore() {
		return this.state;
	}

}

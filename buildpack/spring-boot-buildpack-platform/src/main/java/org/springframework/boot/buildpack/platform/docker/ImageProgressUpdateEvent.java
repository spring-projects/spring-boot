/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.buildpack.platform.docker;

import org.jspecify.annotations.Nullable;

/**
 * A {@link ProgressUpdateEvent} fired for image events.
 *
 * @author Phillip Webb
 * @author Scott Frederick
 * @since 2.4.0
 */
public class ImageProgressUpdateEvent extends ProgressUpdateEvent {

	private final @Nullable String id;

	protected ImageProgressUpdateEvent(@Nullable String id, String status, @Nullable ProgressDetail progressDetail,
			@Nullable String progress) {
		super(status, progressDetail, progress);
		this.id = id;
	}

	/**
	 * Returns the ID of the image layer being updated if available.
	 * @return the ID of the updated layer or {@code null}
	 */
	public @Nullable String getId() {
		return this.id;
	}

}

/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.actuate.info;

import java.util.LinkedHashMap;
import java.util.Map;

import org.jspecify.annotations.Nullable;

/**
 * A simple {@link InfoContributor} that exposes a map.
 *
 * @author Dave Syer
 * @since 1.4.0
 */
public class MapInfoContributor implements InfoContributor {

	private final Map<String, @Nullable Object> info;

	public MapInfoContributor(Map<String, Object> info) {
		this.info = new LinkedHashMap<>(info);
	}

	@Override
	public void contribute(Info.Builder builder) {
		builder.withDetails(this.info);
	}

}

/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.jackson2.only;

import org.jspecify.annotations.Nullable;

/**
 * POJO for serialization to JSON.
 *
 * @author Andy Wilkinson
 */
class JsonPojo {

	private @Nullable String alpha;

	private @Nullable String bravo;

	@Nullable String getAlpha() {
		return this.alpha;
	}

	void setAlpha(@Nullable String alpha) {
		this.alpha = alpha;
	}

	@Nullable String getBravo() {
		return this.bravo;
	}

	void setBravo(@Nullable String bravo) {
		this.bravo = bravo;
	}

}

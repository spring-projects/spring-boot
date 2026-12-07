/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.configurationsample.inheritance;

public class OverrideChildProperties extends BaseProperties {

	private long longValue;

	private final CustomNest nest = new CustomNest();

	public long getLongValue() {
		return this.longValue;
	}

	public void setLongValue(long longValue) {
		this.longValue = longValue;
	}

	@Override
	public CustomNest getNest() {
		return this.nest;
	}

	public static class CustomNest extends Nest {

		private long longValue;

		public long getLongValue() {
			return this.longValue;
		}

		public void setLongValue(long longValue) {
			this.longValue = longValue;
		}

	}

}

/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build.architecture.tangled;

import org.springframework.boot.build.architecture.tangled.sub.TangledTwo;

public final class TangledOne {

	public static final String ID = TangledTwo.class.getName() + "One";

	private TangledOne() {

	}

}

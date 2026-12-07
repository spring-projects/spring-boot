/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build.architecture.untangled;

import org.springframework.boot.build.architecture.untangled.sub.UntangledTwo;

public final class UntangledOne {

	public static final String ID = UntangledTwo.class.getName() + "One";

	private UntangledOne() {

	}

}

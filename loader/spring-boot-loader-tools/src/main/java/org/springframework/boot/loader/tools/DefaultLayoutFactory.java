/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.loader.tools;

import java.io.File;

/**
 * Default implementation of {@link LayoutFactory}.
 *
 * @author Phillip Webb
 * @since 1.5.0
 */
public class DefaultLayoutFactory implements LayoutFactory {

	@Override
	public Layout getLayout(File source) {
		return Layouts.forFile(source);
	}

}

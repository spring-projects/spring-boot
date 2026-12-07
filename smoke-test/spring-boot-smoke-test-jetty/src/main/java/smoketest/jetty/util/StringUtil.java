/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.jetty.util;

import java.util.Arrays;

public final class StringUtil {

	private StringUtil() {
	}

	public static String repeat(char c, int length) {
		char[] chars = new char[length];
		Arrays.fill(chars, c);
		return new String(chars);
	}

}

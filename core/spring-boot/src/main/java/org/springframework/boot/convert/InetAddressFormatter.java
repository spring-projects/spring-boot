/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.convert;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.text.ParseException;
import java.util.Locale;

import org.springframework.format.Formatter;

/**
 * {@link Formatter} for {@link InetAddress}.
 *
 * @author Phillip Webb
 */
final class InetAddressFormatter implements Formatter<InetAddress> {

	@Override
	public String print(InetAddress object, Locale locale) {
		return object.getHostAddress();
	}

	@Override
	public InetAddress parse(String text, Locale locale) throws ParseException {
		try {
			return InetAddress.getByName(text);
		}
		catch (UnknownHostException ex) {
			throw new IllegalStateException("Unknown host " + text, ex);
		}
	}

}

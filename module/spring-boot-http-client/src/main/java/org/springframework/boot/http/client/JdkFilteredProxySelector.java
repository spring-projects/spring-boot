/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.http.client;

import java.io.IOException;
import java.net.Proxy;
import java.net.ProxySelector;
import java.net.SocketAddress;
import java.net.URI;
import java.util.List;

import org.jspecify.annotations.Nullable;

/**
 * JDK {@link ProxySelector} to check a URL is not filtered by a
 * {@link InetAddressFilter}.
 *
 * @author Phillip Webb
 */
class JdkFilteredProxySelector extends ProxySelector {

	private final @Nullable ProxySelector delegate;

	private final UrlHostFilter urlHostFilter;

	JdkFilteredProxySelector(@Nullable ProxySelector delegate, UrlHostFilter urlHostFilter) {
		this.delegate = delegate;
		this.urlHostFilter = urlHostFilter;
	}

	@Override
	public List<Proxy> select(URI uri) {
		this.urlHostFilter.throwIfFiltered(uri);
		return (this.delegate != null) ? this.delegate.select(uri) : List.of(Proxy.NO_PROXY);
	}

	@Override
	public void connectFailed(URI uri, SocketAddress address, IOException ex) {
		if (this.delegate != null) {
			this.delegate.connectFailed(uri, address, ex);
		}
	}

}

/*
 * Copyright 2012-present the original author or authors.
 */

package org.springframework.boot.http.client;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatNoException;

/**
 * Tests for {@link UrlHostFilter}.
 *
 * @author Phillip Webb
 */
class UrlHostFilterTests {

	@Test
	void throwIfFilteredWhenFilteredThrowsException() {
		UrlHostFilter filter = new UrlHostFilter(InetAddressFilter.externalAddresses());
		assertThatExceptionOfType(FilteredHostException.class)
			.isThrownBy(() -> filter.throwIfFiltered(new URI("http://localhost")));
	}

	@Test
	void throwIfFilteredWhenNotFilteredDoesNotThrowsException() {
		UrlHostFilter filter = new UrlHostFilter(InetAddressFilter.internalAddresses());
		assertThatNoException().isThrownBy(() -> filter.throwIfFiltered(new URI("http://localhost")));
	}

	@Test
	void throwIfFilteredWhenNoHostDoesNotThrowException() {
		UrlHostFilter filter = new UrlHostFilter(InetAddressFilter.externalAddresses());
		assertThatNoException().isThrownBy(() -> filter.throwIfFiltered(new URI("/api/users")));
		assertThatNoException().isThrownBy(() -> filter.throwIfFiltered(new URI("mailto:test@example.com")));
	}

	@Test
	void throwIfFilteredResolvesDefaultHttpPort() {
		AtomicInteger checkedPort = new AtomicInteger();
		InetAddressFilter inetAddressFilter = new InetAddressFilter() {
			@Override
			public boolean matches(InetSocketAddress address) {
				checkedPort.set(address.getPort());
				return true;
			}

			@Override
			public boolean matches(InetAddress address) {
				return true;
			}
		};
		UrlHostFilter filter = new UrlHostFilter(inetAddressFilter);
		filter.throwIfFiltered(URI.create("http://localhost"));
		assertThat(checkedPort.get()).isEqualTo(80);
	}

	@Test
	void throwIfFilteredResolvesDefaultHttpsPort() {
		AtomicInteger checkedPort = new AtomicInteger();
		InetAddressFilter inetAddressFilter = new InetAddressFilter() {
			@Override
			public boolean matches(InetSocketAddress address) {
				checkedPort.set(address.getPort());
				return true;
			}

			@Override
			public boolean matches(InetAddress address) {
				return true;
			}
		};
		UrlHostFilter filter = new UrlHostFilter(inetAddressFilter);
		filter.throwIfFiltered(URI.create("https://localhost"));
		assertThat(checkedPort.get()).isEqualTo(443);
	}

	@Test
	void throwIfFilteredPreservesExplicitPort() {
		AtomicInteger checkedPort = new AtomicInteger();
		InetAddressFilter inetAddressFilter = new InetAddressFilter() {
			@Override
			public boolean matches(InetSocketAddress address) {
				checkedPort.set(address.getPort());
				return true;
			}

			@Override
			public boolean matches(InetAddress address) {
				return true;
			}
		};
		UrlHostFilter filter = new UrlHostFilter(inetAddressFilter);
		filter.throwIfFiltered(URI.create("https://localhost:8443"));
		assertThat(checkedPort.get()).isEqualTo(8443);
	}

}

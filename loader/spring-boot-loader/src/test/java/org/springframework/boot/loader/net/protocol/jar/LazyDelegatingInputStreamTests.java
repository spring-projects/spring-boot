/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.loader.net.protocol.jar;

import java.io.IOException;
import java.io.InputStream;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link LazyDelegatingInputStream}.
 *
 * @author Phillip Webb
 */
class LazyDelegatingInputStreamTests {

	private InputStream delegate = mock(InputStream.class);

	private TestLazyDelegatingInputStream inputStream = new TestLazyDelegatingInputStream();

	@Test
	void noOperationsDoesNotGetDelegateInputStream() {
		then(this.delegate).shouldHaveNoInteractions();
	}

	@Test
	void readDelegatesToInputStream() throws Exception {
		this.inputStream.read();
		then(this.delegate).should().read();
	}

	@Test
	void readWithByteArrayDelegatesToInputStream() throws Exception {
		byte[] bytes = new byte[1];
		this.inputStream.read(bytes);
		then(this.delegate).should().read(bytes);
	}

	@Test
	void readWithByteArrayAndOffsetAndLenDelegatesToInputStream() throws Exception {
		byte[] bytes = new byte[1];
		this.inputStream.read(bytes, 0, 1);
		then(this.delegate).should().read(bytes, 0, 1);
	}

	@Test
	void skipDelegatesToInputStream() throws Exception {
		this.inputStream.skip(10);
		then(this.delegate).should().skip(10);
	}

	@Test
	void availableDelegatesToInputStream() throws Exception {
		this.inputStream.available();
		then(this.delegate).should().available();
	}

	@Test
	void markSupportedDelegatesToInputStream() {
		this.inputStream.markSupported();
		then(this.delegate).should().markSupported();
	}

	@Test
	void markDelegatesToInputStream() {
		this.inputStream.mark(10);
		then(this.delegate).should().mark(10);
	}

	@Test
	void resetDelegatesToInputStream() throws Exception {
		this.inputStream.reset();
		then(this.delegate).should().reset();
	}

	@Test
	void closeWhenDelegateNotCreatedDoesNothing() throws Exception {
		this.inputStream.close();
		then(this.delegate).shouldHaveNoInteractions();
	}

	@Test
	void closeDelegatesToInputStream() throws Exception {
		this.inputStream.available();
		this.inputStream.close();
		then(this.delegate).should().close();
	}

	@Test
	void getDelegateInputStreamIsOnlyCalledOnce() throws Exception {
		this.inputStream.available();
		this.inputStream.mark(10);
		this.inputStream.read();
		assertThat(this.inputStream.count).isOne();
	}

	private final class TestLazyDelegatingInputStream extends LazyDelegatingInputStream {

		private int count;

		@Override
		protected InputStream getDelegateInputStream() throws IOException {
			this.count++;
			return LazyDelegatingInputStreamTests.this.delegate;
		}

	}

}

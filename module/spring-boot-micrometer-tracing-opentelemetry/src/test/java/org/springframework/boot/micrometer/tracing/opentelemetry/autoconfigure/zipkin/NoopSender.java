/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.micrometer.tracing.opentelemetry.autoconfigure.zipkin;

import java.io.IOException;
import java.util.List;

import zipkin2.reporter.BytesMessageSender;
import zipkin2.reporter.Encoding;

class NoopSender extends BytesMessageSender.Base {

	NoopSender(Encoding encoding) {
		super(encoding);
	}

	@Override
	public int messageMaxBytes() {
		return 1024;
	}

	@Override
	public void send(List<byte[]> encodedSpans) {
	}

	@Override
	public void close() throws IOException {
	}

}

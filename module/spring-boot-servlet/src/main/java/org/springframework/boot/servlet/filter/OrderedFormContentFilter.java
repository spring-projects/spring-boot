/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.servlet.filter;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.core.Ordered;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.FormContentFilter;

/**
 * {@link FormContentFilter} that also implements {@link Ordered}.
 * <p>
 * Optionally enforces a maximum form content size for the non-POST methods this
 * filter parses (PUT, PATCH, DELETE, QUERY), mirroring the limit the servlet
 * container applies to POST form content (for example Tomcat's
 * {@code maxPostSize}, exposed in Boot as
 * {@code server.tomcat.max-http-form-post-size}). Without this check the
 * configured limit is silently unenforced on those methods: the container
 * only parses POST form content, and this filter reads the full body itself.
 *
 * @author Joao Pedro Evangelista
 * @author Brian Clozel
 * @since 4.0.0
 */
public class OrderedFormContentFilter extends FormContentFilter implements OrderedFilter {

	/**
	 * Higher order to ensure the filter is applied before Spring Security.
	 */
	public static final int DEFAULT_ORDER = REQUEST_WRAPPER_FILTER_MAX_ORDER - 9900;

	private static final List<String> FORM_METHODS = Arrays.asList("PUT", "PATCH", "DELETE", "QUERY");

	private int order = DEFAULT_ORDER;

	/**
	 * Maximum size (in bytes) of form content parsed by this filter.
	 * A negative value (the default) disables enforcement.
	 */
	private long maxFormPostSize = -1;

	@Override
	public int getOrder() {
		return this.order;
	}

	/**
	 * Set the order for this filter.
	 * @param order the order to set
	 */
	public void setOrder(int order) {
		this.order = order;
	}

	/**
	 * Set the maximum size (in bytes) of form content this filter will parse
	 * for PUT, PATCH, DELETE and QUERY requests. Requests whose form content
	 * exceeds the limit are rejected with HTTP 413 (Content Too Large), the
	 * same outcome the container produces for an over-limit POST. Set to a
	 * negative value to disable enforcement.
	 * @param maxFormPostSize the maximum form content size in bytes
	 */
	public void setMaxFormPostSize(long maxFormPostSize) {
		this.maxFormPostSize = maxFormPostSize;
	}

	public long getMaxFormPostSize() {
		return this.maxFormPostSize;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
			FilterChain filterChain) throws ServletException, IOException {
		if (this.maxFormPostSize < 0 || !isFormContent(request)) {
			super.doFilterInternal(request, response, filterChain);
			return;
		}
		long contentLength = request.getContentLengthLong();
		if (contentLength > this.maxFormPostSize) {
			response.sendError(HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE);
			return;
		}
		if (contentLength < 0) {
			// Chunked body: enforce while reading. A limit breach aborts the
			// parse with a FormContentTooLargeException, translated here into
			// the same 413 response the container produces for an over-limit
			// POST (the parse runs inside this call, before the response is
			// committed).
			try {
				super.doFilterInternal(new LimitedRequestWrapper(request, this.maxFormPostSize), response,
						filterChain);
			}
			catch (FormContentTooLargeException ex) {
				if (response.isCommitted()) {
					throw ex;
				}
				response.sendError(HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE);
			}
			return;
		}
		super.doFilterInternal(request, response, filterChain);
	}

	private boolean isFormContent(HttpServletRequest request) {
		String contentType = request.getContentType();
		if (!StringUtils.hasLength(contentType) || !FORM_METHODS.contains(request.getMethod())) {
			return false;
		}
		try {
			return MediaType.APPLICATION_FORM_URLENCODED.includes(MediaType.parseMediaType(contentType));
		}
		catch (IllegalArgumentException ex) {
			return false;
		}
	}

	/**
	 * {@link IOException} raised when form content read through a
	 * {@link LimitedInputStream} exceeds the configured maximum. Caught by
	 * {@link OrderedFormContentFilter#doFilterInternal} and translated into an
	 * HTTP 413 (Content Too Large) response, mirroring the container's handling
	 * of an over-limit POST.
	 */
	private static class FormContentTooLargeException extends IOException {

		FormContentTooLargeException(long maxBytes) {
			super("Form content exceeded the maximum allowed size of " + maxBytes + " bytes");
		}

	}

	private static class LimitedRequestWrapper extends HttpServletRequestWrapper {

		private final long maxBytes;

		LimitedRequestWrapper(HttpServletRequest request, long maxBytes) {
			super(request);
			this.maxBytes = maxBytes;
		}

		@Override
		public ServletInputStream getInputStream() throws IOException {
			return new LimitedInputStream(super.getInputStream(), this.maxBytes);
		}
	}

	private static class LimitedInputStream extends ServletInputStream {

		private final ServletInputStream delegate;

		private final long maxBytes;

		private long read;

		LimitedInputStream(ServletInputStream delegate, long maxBytes) {
			this.delegate = delegate;
			this.maxBytes = maxBytes;
		}

		private void checkLimit(int n) throws IOException {
			this.read += n;
			if (this.read > this.maxBytes) {
				throw new FormContentTooLargeException(this.maxBytes);
			}
		}

		@Override
		public int read() throws IOException {
			int b = this.delegate.read();
			if (b != -1) {
				checkLimit(1);
			}
			return b;
		}

		@Override
		public int read(byte[] b, int off, int len) throws IOException {
			int n = this.delegate.read(b, off, len);
			if (n > 0) {
				checkLimit(n);
			}
			return n;
		}

		@Override
		public boolean isFinished() {
			return this.delegate.isFinished();
		}

		@Override
		public boolean isReady() {
			return this.delegate.isReady();
		}

		@Override
		public void setReadListener(ReadListener readListener) {
			this.delegate.setReadListener(readListener);
		}
	}

}

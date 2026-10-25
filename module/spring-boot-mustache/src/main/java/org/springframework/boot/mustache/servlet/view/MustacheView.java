/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.mustache.servlet.view;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.Charset;
import java.util.Locale;
import java.util.Map;

import com.samskivert.mustache.Mustache.Compiler;
import com.samskivert.mustache.Template;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.Nullable;

import org.springframework.context.ApplicationContext;
import org.springframework.core.io.Resource;
import org.springframework.util.Assert;
import org.springframework.web.servlet.View;
import org.springframework.web.servlet.view.AbstractTemplateView;

/**
 * Spring MVC {@link View} using the Mustache template engine.
 *
 * @author Brian Clozel
 * @author Dave Syer
 * @author Phillip Webb
 * @author Van Vo
 * @since 4.0.0
 */
public class MustacheView extends AbstractTemplateView {

	private final Object templateLock = new Object();

	private @Nullable Compiler compiler;

	private @Nullable Charset charset;

	private boolean cache;

	private volatile @Nullable Template cachedTemplate;

	/**
	 * Set the Mustache compiler to be used by this view.
	 * <p>
	 * Typically this property is not set directly. Instead a single {@link Compiler} is
	 * expected in the Spring application context which is used to compile Mustache
	 * templates.
	 * @param compiler the Mustache compiler
	 */
	public void setCompiler(Compiler compiler) {
		this.compiler = compiler;
		this.cachedTemplate = null;
	}

	/**
	 * Set the {@link Charset} used for reading Mustache template files.
	 * @param charset the charset
	 * @since 4.1.0
	 */
	public void setCharset(@Nullable Charset charset) {
		this.charset = charset;
		this.cachedTemplate = null;
	}

	/**
	 * Set the name of the charset used for reading Mustache template files.
	 * @param charset the charset
	 * @deprecated since 4.1.0 for removal in 4.3.0 in favor of
	 * {@link #setCharset(Charset)}
	 */
	@Deprecated(since = "4.1.0", forRemoval = true)
	public void setCharset(@Nullable String charset) {
		setCharset((charset != null) ? Charset.forName(charset) : null);
	}

	/**
	 * Set whether to cache the compiled template. Defaults to {@code false}.
	 * @param cache whether to cache the compiled template
	 * @since 4.2.0
	 */
	public void setCache(boolean cache) {
		this.cache = cache;
		if (!cache) {
			this.cachedTemplate = null;
		}
	}

	@Override
	public void setUrl(@Nullable String url) {
		super.setUrl(url);
		this.cachedTemplate = null;
	}

	@Override
	public boolean checkResource(Locale locale) throws Exception {
		Resource resource = getResource();
		return resource != null;
	}

	@Override
	protected void renderMergedTemplateModel(Map<String, Object> model, HttpServletRequest request,
			HttpServletResponse response) throws Exception {
		getTemplate().execute(model, response.getWriter());
	}

	private Template getTemplate() throws IOException {
		if (!this.cache) {
			return createTemplate();
		}
		Template template = this.cachedTemplate;
		if (template == null) {
			synchronized (this.templateLock) {
				template = this.cachedTemplate;
				if (template == null) {
					template = createTemplate();
					this.cachedTemplate = template;
				}
			}
		}
		return template;
	}

	private @Nullable Resource getResource() {
		ApplicationContext applicationContext = getApplicationContext();
		String url = getUrl();
		if (applicationContext == null || url == null) {
			return null;
		}
		Resource resource = applicationContext.getResource(url);
		return (resource.exists()) ? resource : null;
	}

	private Template createTemplate() throws IOException {
		Resource resource = getResource();
		Assert.state(resource != null, "'resource' must not be null");
		try (Reader reader = getReader(resource)) {
			Assert.state(this.compiler != null, "'compiler' must not be null");
			return this.compiler.compile(reader);
		}
	}

	private Reader getReader(Resource resource) throws IOException {
		if (this.charset != null) {
			return new InputStreamReader(resource.getInputStream(), this.charset);
		}
		return new InputStreamReader(resource.getInputStream());
	}

}

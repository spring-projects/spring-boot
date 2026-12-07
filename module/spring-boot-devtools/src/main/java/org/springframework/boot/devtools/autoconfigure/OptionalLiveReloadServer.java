/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.devtools.autoconfigure;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.jspecify.annotations.Nullable;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.boot.devtools.livereload.LiveReloadServer;
import org.springframework.core.log.LogMessage;

/**
 * Manages an optional {@link LiveReloadServer}. The {@link LiveReloadServer} may
 * gracefully fail to start (e.g. because of a port conflict) or may be omitted entirely.
 *
 * @author Phillip Webb
 * @since 1.3.0
 * @deprecated since 4.1.0 for removal in 4.3.0 with no replacement.
 */
@Deprecated(since = "4.1.0", forRemoval = true)
@SuppressWarnings("removal")
public class OptionalLiveReloadServer implements InitializingBean {

	private static final Log logger = LogFactory.getLog(OptionalLiveReloadServer.class);

	private @Nullable LiveReloadServer server;

	/**
	 * Create a new {@link OptionalLiveReloadServer} instance.
	 * @param server the server to manage or {@code null}
	 */
	public OptionalLiveReloadServer(@Nullable LiveReloadServer server) {
		this.server = server;
	}

	@Override
	public void afterPropertiesSet() throws Exception {
		startServer();
	}

	void startServer() {
		if (this.server != null) {
			try {
				int port = this.server.getPort();
				if (!this.server.isStarted()) {
					port = this.server.start();
				}
				logger.info(LogMessage.format("LiveReload server is running on port %s", port));
			}
			catch (Exception ex) {
				logger.warn("Unable to start LiveReload server");
				logger.debug("Live reload start error", ex);
				this.server = null;
			}
		}
	}

	/**
	 * Trigger LiveReload if the server is up and running.
	 */
	public void triggerReload() {
		if (this.server != null) {
			this.server.triggerReload();
		}
	}

}

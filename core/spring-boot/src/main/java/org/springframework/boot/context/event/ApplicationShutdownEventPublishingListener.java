/*
 * Copyright 2012-present the original author or authors.
 */

package org.springframework.boot.context.event;

import org.springframework.context.ApplicationListener;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.event.ContextClosedEvent;

/**
 * {@link ApplicationListener} that publishes an {@link ApplicationShutdownEvent} when the
 * root application context is closed.
 *
 * @author Michal Domagala
 * @since 4.2.1
 */
public class ApplicationShutdownEventPublishingListener implements ApplicationListener<ContextClosedEvent> {

	@Override
	public void onApplicationEvent(ContextClosedEvent event) {
		if (event.getApplicationContext() instanceof ConfigurableApplicationContext context
				&& context.getParent() == null) {
			context.publishEvent(new ApplicationShutdownEvent(context));
		}
	}

}

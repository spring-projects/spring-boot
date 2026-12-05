/*
 * Copyright 2012-present the original author or authors.
 */

package org.springframework.boot.context.event;

import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.event.ApplicationContextEvent;

/**
 * Event published when a Spring Boot application is shutting down.
 * <p>
 * The event is published once, while the application's root context is being closed.
 * Closing a child context does not trigger it. The event is published before the context
 * stops its {@link org.springframework.context.Lifecycle Lifecycle} beans (including
 * {@link org.springframework.context.SmartLifecycle SmartLifecycle} beans) and before it
 * destroys its singleton beans and invokes their {@code @PreDestroy} methods. The context
 * is therefore still active when the event is published, and its beans can still be used.
 *
 * @author Michal Domagala
 * @since 4.2.1
 * @see ApplicationStartedEvent
 * @see ApplicationReadyEvent
 */
@SuppressWarnings("serial")
public class ApplicationShutdownEvent extends ApplicationContextEvent {

	/**
	 * Create a new {@link ApplicationShutdownEvent} instance.
	 * @param context the context that is being closed
	 */
	public ApplicationShutdownEvent(ConfigurableApplicationContext context) {
		super(context);
	}

}

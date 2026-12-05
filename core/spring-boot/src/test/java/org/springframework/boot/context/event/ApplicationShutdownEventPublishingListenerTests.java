/*
 * Copyright 2012-present the original author or authors.
 */

package org.springframework.boot.context.event;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.support.GenericApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link ApplicationShutdownEventPublishingListener}.
 *
 * @author Michal Domagala
 */
class ApplicationShutdownEventPublishingListenerTests {

	private final ApplicationShutdownEventPublishingListener listener = new ApplicationShutdownEventPublishingListener();

	@Test
	void publishesApplicationShutdownEventWhenRootContextIsClosed() {
		GenericApplicationContext context = new GenericApplicationContext();
		TestApplicationShutdownEventListener eventListener = new TestApplicationShutdownEventListener();
		context.addApplicationListener(eventListener);
		context.addApplicationListener(this.listener);
		context.refresh();
		try {
			context.publishEvent(new ContextClosedEvent(context));
			assertThat(eventListener.events).hasSize(1);
			ApplicationShutdownEvent event = eventListener.events.get(0);
			assertThat(event.getApplicationContext()).isSameAs(context);
		}
		finally {
			context.close();
		}
	}

	@Test
	void doesNotPublishApplicationShutdownEventWhenChildContextIsClosed() {
		GenericApplicationContext parent = new GenericApplicationContext();
		parent.refresh();
		GenericApplicationContext child = new GenericApplicationContext();
		child.setParent(parent);
		TestApplicationShutdownEventListener eventListener = new TestApplicationShutdownEventListener();
		child.addApplicationListener(eventListener);
		child.addApplicationListener(this.listener);
		child.refresh();
		try {
			child.publishEvent(new ContextClosedEvent(child));
			assertThat(eventListener.events).isEmpty();
		}
		finally {
			child.close();
			parent.close();
		}
	}

	static class TestApplicationShutdownEventListener implements ApplicationListener<ApplicationShutdownEvent> {

		private final List<ApplicationShutdownEvent> events = new ArrayList<>();

		@Override
		public void onApplicationEvent(ApplicationShutdownEvent event) {
			this.events.add(event);
		}

	}

}

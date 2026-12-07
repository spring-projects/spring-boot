/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.autoconfigure.task;

import org.springframework.core.Ordered;
import org.springframework.core.task.TaskDecorator;

/**
 * {@link TaskDecorator} that is {@link Ordered ordered}.
 *
 * @author Andy Wilkinson
 */
class OrderedTaskDecorator implements TaskDecorator, Ordered {

	private final int order;

	OrderedTaskDecorator() {
		this(0);
	}

	OrderedTaskDecorator(int order) {
		this.order = order;
	}

	@Override
	public int getOrder() {
		return this.order;
	}

	@Override
	public Runnable decorate(Runnable runnable) {
		return runnable;
	}

}

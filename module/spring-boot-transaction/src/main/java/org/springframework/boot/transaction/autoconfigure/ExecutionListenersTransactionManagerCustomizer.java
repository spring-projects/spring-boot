/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.transaction.autoconfigure;

import java.util.List;

import org.springframework.transaction.ConfigurableTransactionManager;
import org.springframework.transaction.TransactionExecutionListener;

/**
 * {@link TransactionManagerCustomizer} that adds {@link TransactionExecutionListener
 * execution listeners} to any transaction manager that is
 * {@link ConfigurableTransactionManager configurable}.
 *
 * @author Andy Wilkinson
 */
class ExecutionListenersTransactionManagerCustomizer
		implements TransactionManagerCustomizer<ConfigurableTransactionManager> {

	private final List<TransactionExecutionListener> listeners;

	ExecutionListenersTransactionManagerCustomizer(List<TransactionExecutionListener> listeners) {
		this.listeners = listeners;
	}

	@Override
	public void customize(ConfigurableTransactionManager transactionManager) {
		this.listeners.forEach(transactionManager::addListener);
	}

}

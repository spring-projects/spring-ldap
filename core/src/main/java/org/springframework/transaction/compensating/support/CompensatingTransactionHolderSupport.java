/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.transaction.compensating.support;

import org.jspecify.annotations.Nullable;

import org.springframework.transaction.compensating.CompensatingTransactionOperationManager;
import org.springframework.transaction.support.ResourceHolderSupport;

/**
 * Base class for compensating transaction resource holders.
 *
 * @author Mattias Hellborg Arthursson
 * @since 1.2
 */
public abstract class CompensatingTransactionHolderSupport extends ResourceHolderSupport {

	private @Nullable CompensatingTransactionOperationManager transactionOperationManager;

	/**
	 * Constructor.
	 * @param manager The {@link CompensatingTransactionOperationManager} to use for
	 * creating Compensating operations.
	 */
	public CompensatingTransactionHolderSupport(CompensatingTransactionOperationManager manager) {
		this.transactionOperationManager = manager;
	}

	/**
	 * Get the actual transacted resource.
	 * @return the transaction's target resource
	 */
	protected abstract Object getTransactedResource();

	/*
	 * @see org.springframework.transaction.support.ResourceHolderSupport#clear()
	 */
	public void clear() {
		super.clear();
		this.transactionOperationManager = null;
	}

	/**
	 * Get the CompensatingTransactionOperationManager to handle the data for the current
	 * transaction.
	 * @return the CompensatingTransactionOperationManager.
	 */
	public @Nullable CompensatingTransactionOperationManager getTransactionOperationManager() {
		return this.transactionOperationManager;
	}

	/**
	 * Set the CompensatingTransactionOperationManager. For testing purposes only.
	 * @param transactionOperationManager the CompensatingTransactionOperationManager to
	 * use.
	 */
	public void setTransactionOperationManager(CompensatingTransactionOperationManager transactionOperationManager) {
		this.transactionOperationManager = transactionOperationManager;
	}

}

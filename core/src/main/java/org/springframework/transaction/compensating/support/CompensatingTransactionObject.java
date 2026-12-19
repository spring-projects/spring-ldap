/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.transaction.compensating.support;

import org.jspecify.annotations.Nullable;

/**
 * Transaction object used by {@link AbstractCompensatingTransactionManagerDelegate}.
 * Keeps a reference to the {@link CompensatingTransactionHolderSupport} associated with
 * the current transaction.
 *
 * @author Mattias Hellborg Arthursson
 * @since 1.2
 */
public class CompensatingTransactionObject {

	private @Nullable CompensatingTransactionHolderSupport holder;

	/**
	 * Constructor.
	 * @param holder the {@link CompensatingTransactionHolderSupport} associated with the
	 * current transaction.
	 */
	public CompensatingTransactionObject(@Nullable CompensatingTransactionHolderSupport holder) {
		this.holder = holder;
	}

	/**
	 * Get the DirContextHolder.
	 * @return the DirContextHolder.
	 */
	public @Nullable CompensatingTransactionHolderSupport getHolder() {
		return this.holder;
	}

	/**
	 * Set the {@link CompensatingTransactionHolderSupport} associated with the current
	 * transaction.
	 * @param holder the {@link CompensatingTransactionHolderSupport} associated with the
	 * current transaction.
	 */
	public void setHolder(CompensatingTransactionHolderSupport holder) {
		this.holder = holder;
	}

}

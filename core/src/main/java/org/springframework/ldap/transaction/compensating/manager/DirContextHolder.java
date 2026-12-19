/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.transaction.compensating.manager;

import javax.naming.directory.DirContext;

import org.springframework.transaction.compensating.CompensatingTransactionOperationManager;
import org.springframework.transaction.compensating.support.CompensatingTransactionHolderSupport;

/**
 * Keeps track of the transaction DirContext. The same DirContext instance will be reused
 * throughout a transaction. Also keeps a {@link CompensatingTransactionOperationManager},
 * responsible for performing operations and keeping track of all changes and storing
 * information necessary for commit or rollback.
 *
 * @author Mattias Hellborg Arthursson
 * @since 1.2
 */
public class DirContextHolder extends CompensatingTransactionHolderSupport {

	private DirContext ctx;

	/**
	 * Constructor.
	 * @param manager The {@link CompensatingTransactionOperationManager}.
	 * @param ctx The DirContext associated with the current transaction.
	 */
	public DirContextHolder(CompensatingTransactionOperationManager manager, DirContext ctx) {
		super(manager);
		this.ctx = ctx;
	}

	/**
	 * Set the DirContext associated with the current transaction.
	 * @param ctx The DirContext associated with the current transaction.
	 */
	public void setCtx(DirContext ctx) {
		this.ctx = ctx;
	}

	/**
	 * Return the DirContext associated with the current transaction.
	 */
	public DirContext getCtx() {
		return this.ctx;
	}

	/*
	 * @see org.springframework.transaction.compensating.support.
	 * CompensatingTransactionHolderSupport#getTransactedResource()
	 */
	protected Object getTransactedResource() {
		return this.ctx;
	}

}

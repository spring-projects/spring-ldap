/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.transaction.compensating;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.transaction.compensating.CompensatingTransactionOperationExecutor;

/**
 * A {@link CompensatingTransactionOperationExecutor} that performs nothing.
 *
 * @author Mattias Hellborg Arthursson
 * @since 1.2
 */
public class NullOperationExecutor implements CompensatingTransactionOperationExecutor {

	private static Logger log = LoggerFactory.getLogger(NullOperationExecutor.class);

	/*
	 * @see org.springframework.ldap.support.transaction.
	 * CompensatingTransactionOperationExecutor#rollback()
	 */
	public void rollback() {
		log.info("Rolling back null operation");
	}

	public void commit() {
		log.info("Committing back null operation");
	}

	public void performOperation() {
		log.info("Performing null operation");
	}

}

/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.transaction.compensating.support;

import java.util.Stack;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.transaction.TransactionSystemException;
import org.springframework.transaction.compensating.CompensatingTransactionOperationExecutor;
import org.springframework.transaction.compensating.CompensatingTransactionOperationFactory;
import org.springframework.transaction.compensating.CompensatingTransactionOperationManager;
import org.springframework.transaction.compensating.CompensatingTransactionOperationRecorder;

/**
 * Default implementation of {@link CompensatingTransactionOperationManager}. Manages a
 * stack of {@link CompensatingTransactionOperationExecutor} objects and performs rollback
 * of these in the reverse order.
 *
 * @author Mattias Hellborg Arthursson
 * @since 1.2
 */
public class DefaultCompensatingTransactionOperationManager implements CompensatingTransactionOperationManager {

	private static Logger log = LoggerFactory.getLogger(DefaultCompensatingTransactionOperationManager.class);

	private Stack<CompensatingTransactionOperationExecutor> operationExecutors = new Stack<>();

	private CompensatingTransactionOperationFactory operationFactory;

	/**
	 * Set the {@link CompensatingTransactionOperationFactory} to use.
	 * @param operationFactory the {@link CompensatingTransactionOperationFactory}.
	 */
	public DefaultCompensatingTransactionOperationManager(CompensatingTransactionOperationFactory operationFactory) {
		this.operationFactory = operationFactory;
	}

	/*
	 * @see org.springframework.transaction.compensating.
	 * CompensatingTransactionOperationManager#performOperation(java.lang.Object,
	 * java.lang.String, java.lang.Object[])
	 */
	public void performOperation(Object resource, String operation, Object[] args) {
		CompensatingTransactionOperationRecorder recorder = this.operationFactory.createRecordingOperation(resource,
				operation);
		CompensatingTransactionOperationExecutor executor = recorder.recordOperation(args);

		executor.performOperation();

		// Don't push the executor until the actual operation passed.
		this.operationExecutors.push(executor);
	}

	/*
	 * @see org.springframework.ldap.support.transaction.
	 * CompensatingTransactionOperationManager#rollback()
	 */
	public void rollback() {
		log.debug("Performing rollback");
		while (!this.operationExecutors.isEmpty()) {
			CompensatingTransactionOperationExecutor rollbackOperation = this.operationExecutors.pop();
			try {
				rollbackOperation.rollback();
			}
			catch (Exception ex) {
				throw new TransactionSystemException("Error occurred during rollback", ex);
			}
		}
	}

	/**
	 * Get the rollback operations. Used for testing purposes.
	 * @return the rollback operations.
	 */
	protected Stack<CompensatingTransactionOperationExecutor> getOperationExecutors() {
		return this.operationExecutors;
	}

	/**
	 * Set the rollback operations. Package protected - for testing purposes only.
	 * @param operationExecutors the rollback operations.
	 */
	void setOperationExecutors(Stack<CompensatingTransactionOperationExecutor> operationExecutors) {
		this.operationExecutors = operationExecutors;
	}

	/*
	 * @see org.springframework.ldap.support.transaction.
	 * CompensatingTransactionOperationManager#commit()
	 */
	public void commit() {
		log.debug("Performing commit");
		for (CompensatingTransactionOperationExecutor operationExecutor : this.operationExecutors) {
			try {
				operationExecutor.commit();
			}
			catch (Exception ex) {
				throw new TransactionSystemException("Error occurred during commit", ex);
			}
		}
	}

}

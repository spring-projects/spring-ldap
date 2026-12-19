/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.transaction.compensating;

import org.jspecify.annotations.Nullable;

import org.springframework.transaction.compensating.CompensatingTransactionOperationExecutor;
import org.springframework.transaction.compensating.CompensatingTransactionOperationManager;
import org.springframework.transaction.compensating.CompensatingTransactionOperationRecorder;

/**
 * A {@link CompensatingTransactionOperationRecorder} performing nothing, returning a
 * {@link NullOperationExecutor} regardless of the input. Instances of this class will be
 * created if the {@link CompensatingTransactionOperationManager} cannot determine any
 * appropriate {@link CompensatingTransactionOperationRecorder} for the current operation.
 *
 * @author Mattias Hellborg Arthursson
 * @since 1.2
 */
public class NullOperationRecorder implements CompensatingTransactionOperationRecorder {

	/*
	 * @see org.springframework.ldap.support.transaction.
	 * CompensatingTransactionOperationRecorder#recordOperation(java.lang.Object[])
	 */
	public CompensatingTransactionOperationExecutor recordOperation(@Nullable Object[] args) {
		return new NullOperationExecutor();
	}

}

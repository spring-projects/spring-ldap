/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.transaction.compensating;

import org.jspecify.annotations.Nullable;

/**
 * An implementation of this interface is responsible for recording data and supplying a
 * {@link CompensatingTransactionOperationExecutor} to be invoked for execution and
 * compensating transaction management of the operation. Recording of an operation should
 * not fail (throwing an Exception), but instead log the result.
 *
 * @author Mattias Hellborg Arthursson
 * @since 1.2
 */
public interface CompensatingTransactionOperationRecorder {

	/**
	 * Record information about the operation performed and return a corresponding
	 * {@link CompensatingTransactionOperationExecutor} to be used if the operation would
	 * need to be rolled back.
	 * @param args The arguments that have been sent to the operation.
	 * @return A {@link CompensatingTransactionOperationExecutor} to be used if the
	 * recorded operation should need to be rolled back.
	 */
	CompensatingTransactionOperationExecutor recordOperation(@Nullable Object[] args);

}

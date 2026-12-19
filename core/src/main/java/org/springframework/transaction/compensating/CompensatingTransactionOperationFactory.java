/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.transaction.compensating;

import org.springframework.transaction.compensating.support.DefaultCompensatingTransactionOperationManager;

/**
 * Factory interface for creating {@link CompensatingTransactionOperationRecorder} objects
 * based on operation method names.
 *
 * @author Mattias Hellborg Arthursson
 * @since 1.2
 * @see DefaultCompensatingTransactionOperationManager
 */
public interface CompensatingTransactionOperationFactory {

	/**
	 * Create an appropriate {@link CompensatingTransactionOperationRecorder} instance
	 * corresponding to the supplied method name.
	 * @param resource The target transaction resource.
	 * @param method the method name to create a
	 * {@link CompensatingTransactionOperationRecorder} for.
	 * @return a new {@link CompensatingTransactionOperationRecorder} instance.
	 */
	CompensatingTransactionOperationRecorder createRecordingOperation(Object resource, String method);

}

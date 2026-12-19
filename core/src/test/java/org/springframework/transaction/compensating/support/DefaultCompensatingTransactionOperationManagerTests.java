/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.transaction.compensating.support;

import java.util.Stack;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.transaction.TransactionSystemException;
import org.springframework.transaction.compensating.CompensatingTransactionOperationExecutor;
import org.springframework.transaction.compensating.CompensatingTransactionOperationFactory;
import org.springframework.transaction.compensating.CompensatingTransactionOperationRecorder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.mock;
import static org.mockito.BDDMockito.verify;
import static org.mockito.BDDMockito.willThrow;

public class DefaultCompensatingTransactionOperationManagerTests {

	private CompensatingTransactionOperationExecutor operationExecutorMock;

	private CompensatingTransactionOperationFactory operationFactoryMock;

	private CompensatingTransactionOperationRecorder operationRecorderMock;

	@BeforeEach
	public void setUp() throws Exception {
		this.operationExecutorMock = mock(CompensatingTransactionOperationExecutor.class);
		this.operationFactoryMock = mock(CompensatingTransactionOperationFactory.class);
		this.operationRecorderMock = mock(CompensatingTransactionOperationRecorder.class);

	}

	@Test
	public void testPerformOperation() {
		Object[] expectedArgs = new Object[0];
		Object expectedResource = new Object();

		given(this.operationFactoryMock.createRecordingOperation(expectedResource, "some method"))
			.willReturn(this.operationRecorderMock);
		given(this.operationRecorderMock.recordOperation(expectedArgs)).willReturn(this.operationExecutorMock);

		DefaultCompensatingTransactionOperationManager tested = new DefaultCompensatingTransactionOperationManager(
				this.operationFactoryMock);
		tested.performOperation(expectedResource, "some method", expectedArgs);
		verify(this.operationExecutorMock).performOperation();

		Stack result = tested.getOperationExecutors();
		assertThat(result.isEmpty()).isFalse();
		assertThat(result.peek()).isSameAs(this.operationExecutorMock);
	}

	@Test
	public void testRollback() {
		DefaultCompensatingTransactionOperationManager tested = new DefaultCompensatingTransactionOperationManager(
				this.operationFactoryMock);
		tested.getOperationExecutors().push(this.operationExecutorMock);

		tested.rollback();
		verify(this.operationExecutorMock).rollback();
	}

	@Test
	public void testRollback_Exception() {
		assertThatExceptionOfType(TransactionSystemException.class).isThrownBy(() -> {
			DefaultCompensatingTransactionOperationManager tested = new DefaultCompensatingTransactionOperationManager(
					this.operationFactoryMock);
			tested.getOperationExecutors().push(this.operationExecutorMock);

			willThrow(new RuntimeException()).given(this.operationExecutorMock).rollback();

			tested.rollback();
		});
	}

	@Test
	public void testCommit() {
		DefaultCompensatingTransactionOperationManager tested = new DefaultCompensatingTransactionOperationManager(
				this.operationFactoryMock);
		tested.getOperationExecutors().push(this.operationExecutorMock);

		tested.commit();
		verify(this.operationExecutorMock).commit();
	}

	@Test
	public void testCommit_Exception() {
		assertThatExceptionOfType(TransactionSystemException.class).isThrownBy(() -> {
			DefaultCompensatingTransactionOperationManager tested = new DefaultCompensatingTransactionOperationManager(
					this.operationFactoryMock);
			tested.getOperationExecutors().push(this.operationExecutorMock);

			willThrow(new RuntimeException()).given(this.operationExecutorMock).commit();

			tested.commit();
		});
	}

}

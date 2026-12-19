/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.transaction.compensating;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.ldap.core.LdapOperations;
import org.springframework.transaction.compensating.CompensatingTransactionOperationExecutor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

public class RenameOperationRecorderTests {

	private LdapOperations ldapOperationsMock;

	@BeforeEach
	public void setUp() throws Exception {
		this.ldapOperationsMock = mock(LdapOperations.class);
	}

	@Test
	public void testRecordOperation() {
		RenameOperationRecorder tested = new RenameOperationRecorder(this.ldapOperationsMock);

		// Perform test
		CompensatingTransactionOperationExecutor operation = tested
			.recordOperation(new Object[] { "ou=someou", "ou=newou" });

		assertThat(operation instanceof RenameOperationExecutor).isTrue();
		RenameOperationExecutor rollbackOperation = (RenameOperationExecutor) operation;
		assertThat(rollbackOperation.getLdapOperations()).isSameAs(this.ldapOperationsMock);
		assertThat(rollbackOperation.getNewDn().toString()).isEqualTo("ou=newou");
		assertThat(rollbackOperation.getOriginalDn().toString()).isEqualTo("ou=someou");
	}

}

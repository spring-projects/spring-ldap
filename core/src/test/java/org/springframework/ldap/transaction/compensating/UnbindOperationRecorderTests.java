/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.transaction.compensating;

import javax.naming.ldap.LdapName;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.ldap.core.LdapOperations;
import org.springframework.ldap.support.LdapUtils;
import org.springframework.transaction.compensating.CompensatingTransactionOperationExecutor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.mock;

public class UnbindOperationRecorderTests {

	private LdapOperations ldapOperationsMock;

	private TempEntryRenamingStrategy renamingStrategyMock;

	@BeforeEach
	public void setUp() throws Exception {
		this.ldapOperationsMock = mock(LdapOperations.class);

		this.renamingStrategyMock = mock(TempEntryRenamingStrategy.class);
	}

	@Test
	public void testRecordOperation() {
		final LdapName expectedTempName = LdapUtils.newLdapName("cn=john doe_temp");
		final LdapName expectedDn = LdapUtils.newLdapName("cn=john doe");
		UnbindOperationRecorder tested = new UnbindOperationRecorder(this.ldapOperationsMock,
				this.renamingStrategyMock);

		given(this.renamingStrategyMock.getTemporaryName(expectedDn)).willReturn(expectedTempName);

		// Perform test
		CompensatingTransactionOperationExecutor operation = tested.recordOperation(new Object[] { expectedDn });

		// Verify result
		assertThat(operation instanceof UnbindOperationExecutor).isTrue();
		UnbindOperationExecutor rollbackOperation = (UnbindOperationExecutor) operation;
		assertThat(rollbackOperation.getLdapOperations()).isSameAs(this.ldapOperationsMock);
		assertThat(rollbackOperation.getOriginalDn()).isSameAs(expectedDn);
		assertThat(rollbackOperation.getTemporaryDn()).isSameAs(expectedTempName);
	}

}

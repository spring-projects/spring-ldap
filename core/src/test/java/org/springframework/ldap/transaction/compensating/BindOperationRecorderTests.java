/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.transaction.compensating;

import javax.naming.directory.BasicAttributes;
import javax.naming.ldap.LdapName;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.ldap.core.LdapOperations;
import org.springframework.ldap.support.LdapUtils;
import org.springframework.transaction.compensating.CompensatingTransactionOperationExecutor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.Mockito.mock;

public class BindOperationRecorderTests {

	private LdapOperations ldapOperationsMock;

	@BeforeEach
	public void setUp() throws Exception {
		this.ldapOperationsMock = mock(LdapOperations.class);

	}

	@Test
	public void testRecordOperation_Name() {
		BindOperationRecorder tested = new BindOperationRecorder(this.ldapOperationsMock);
		LdapName expectedDn = LdapUtils.newLdapName("cn=John Doe");

		Object expectedObject = new Object();
		BasicAttributes expectedAttributes = new BasicAttributes();
		// Perform test.
		CompensatingTransactionOperationExecutor operation = tested
			.recordOperation(new Object[] { expectedDn, expectedObject, expectedAttributes });

		assertThat(operation instanceof BindOperationExecutor).isTrue();
		BindOperationExecutor rollbackOperation = (BindOperationExecutor) operation;
		assertThat(rollbackOperation.getDn()).isSameAs(expectedDn);
		assertThat(rollbackOperation.getLdapOperations()).isSameAs(this.ldapOperationsMock);
		assertThat(rollbackOperation.getOriginalObject()).isSameAs(expectedObject);
		assertThat(expectedAttributes).isSameAs(rollbackOperation.getOriginalAttributes());
	}

	@Test
	public void testPerformOperation_String() {
		BindOperationRecorder tested = new BindOperationRecorder(this.ldapOperationsMock);
		String expectedDn = "cn=John Doe";

		Object expectedObject = new Object();
		BasicAttributes expectedAttributes = new BasicAttributes();
		// Perform test.
		CompensatingTransactionOperationExecutor operation = tested
			.recordOperation(new Object[] { expectedDn, expectedObject, expectedAttributes });

		assertThat(operation instanceof BindOperationExecutor).isTrue();
		BindOperationExecutor rollbackOperation = (BindOperationExecutor) operation;
		assertThat(rollbackOperation.getDn().toString()).isEqualTo(expectedDn);
		assertThat(rollbackOperation.getLdapOperations()).isSameAs(this.ldapOperationsMock);
	}

	@Test
	public void testPerformOperation_Invalid() {
		assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> {
			BindOperationRecorder tested = new BindOperationRecorder(this.ldapOperationsMock);
			Object expectedDn = new Object();

			// Perform test.
			tested.recordOperation(new Object[] { expectedDn });
		});
	}

}

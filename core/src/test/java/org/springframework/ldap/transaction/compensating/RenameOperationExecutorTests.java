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

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

public class RenameOperationExecutorTests {

	private LdapOperations ldapOperationsMock;

	@BeforeEach
	public void setUp() throws Exception {
		this.ldapOperationsMock = mock(LdapOperations.class);
	}

	@Test
	public void testPerformOperation() {
		LdapName expectedNewName = LdapUtils.newLdapName("ou=newOu");
		LdapName expectedOldName = LdapUtils.newLdapName("ou=someou");
		RenameOperationExecutor tested = new RenameOperationExecutor(this.ldapOperationsMock, expectedOldName,
				expectedNewName);

		// Perform test.
		tested.performOperation();

		verify(this.ldapOperationsMock).rename(expectedOldName, expectedNewName);
	}

	@Test
	public void testCommit() {
		LdapName expectedNewName = LdapUtils.newLdapName("ou=newOu");
		LdapName expectedOldName = LdapUtils.newLdapName("ou=someou");
		RenameOperationExecutor tested = new RenameOperationExecutor(this.ldapOperationsMock, expectedOldName,
				expectedNewName);

		// Nothing to do for this operation.
		verifyNoMoreInteractions(this.ldapOperationsMock);

		// Perform test.
		tested.commit();
	}

	@Test
	public void testRollback() {
		LdapName expectedNewName = LdapUtils.newLdapName("ou=newOu");
		LdapName expectedOldName = LdapUtils.newLdapName("ou=someou");
		RenameOperationExecutor tested = new RenameOperationExecutor(this.ldapOperationsMock, expectedOldName,
				expectedNewName);

		// Perform test.
		tested.rollback();

		verify(this.ldapOperationsMock).rename(expectedNewName, expectedOldName);
	}

}

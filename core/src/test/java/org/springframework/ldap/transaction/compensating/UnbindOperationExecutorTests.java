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

public class UnbindOperationExecutorTests {

	private LdapOperations ldapOperationsMock;

	@BeforeEach
	public void setUp() throws Exception {
		this.ldapOperationsMock = mock(LdapOperations.class);
	}

	@Test
	public void testPerformOperation() {
		LdapName expectedOldName = LdapUtils.newLdapName("cn=oldDn");
		LdapName expectedTempName = LdapUtils.newLdapName("cn=newDn");
		UnbindOperationExecutor tested = new UnbindOperationExecutor(this.ldapOperationsMock, expectedOldName,
				expectedTempName);

		// Perform test
		tested.performOperation();

		verify(this.ldapOperationsMock).rename(expectedOldName, expectedTempName);
	}

	@Test
	public void testCommit() {
		LdapName expectedOldName = LdapUtils.newLdapName("cn=oldDn");
		LdapName expectedTempName = LdapUtils.newLdapName("cn=newDn");
		UnbindOperationExecutor tested = new UnbindOperationExecutor(this.ldapOperationsMock, expectedOldName,
				expectedTempName);

		// Perform test
		tested.commit();
		verify(this.ldapOperationsMock).unbind(expectedTempName);
	}

	@Test
	public void testRollback() {
		LdapName expectedOldName = LdapUtils.newLdapName("cn=oldDn");
		LdapName expectedTempName = LdapUtils.newLdapName("cn=newDn");
		UnbindOperationExecutor tested = new UnbindOperationExecutor(this.ldapOperationsMock, expectedOldName,
				expectedTempName);

		// Perform test
		tested.rollback();
		verify(this.ldapOperationsMock).rename(expectedTempName, expectedOldName);
	}

}

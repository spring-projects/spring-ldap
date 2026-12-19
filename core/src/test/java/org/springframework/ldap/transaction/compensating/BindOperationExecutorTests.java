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

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

public class BindOperationExecutorTests {

	private LdapOperations ldapOperationsMock;

	@BeforeEach
	public void setUp() throws Exception {
		this.ldapOperationsMock = mock(LdapOperations.class);
	}

	@Test
	public void testPerformOperation() {
		LdapName expectedDn = LdapUtils.newLdapName("cn=john doe");
		Object expectedObject = new Object();
		BasicAttributes expectedAttributes = new BasicAttributes();
		BindOperationExecutor tested = new BindOperationExecutor(this.ldapOperationsMock, expectedDn, expectedObject,
				expectedAttributes);

		// perform teste
		tested.performOperation();

		verify(this.ldapOperationsMock).bind(expectedDn, expectedObject, expectedAttributes);
	}

	@Test
	public void testCommit() {
		LdapName expectedDn = LdapUtils.newLdapName("cn=john doe");
		Object expectedObject = new Object();
		BasicAttributes expectedAttributes = new BasicAttributes();
		BindOperationExecutor tested = new BindOperationExecutor(this.ldapOperationsMock, expectedDn, expectedObject,
				expectedAttributes);

		verifyNoMoreInteractions(this.ldapOperationsMock);

		// perform teste
		tested.commit();
	}

	@Test
	public void testRollback() {
		LdapName expectedDn = LdapUtils.newLdapName("cn=john doe");
		BindOperationExecutor tested = new BindOperationExecutor(this.ldapOperationsMock, expectedDn, null, null);

		// perform teste
		tested.rollback();

		verify(this.ldapOperationsMock).unbind(expectedDn);
	}

}

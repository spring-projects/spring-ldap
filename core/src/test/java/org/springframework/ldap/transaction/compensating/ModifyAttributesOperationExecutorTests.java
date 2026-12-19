/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.transaction.compensating;

import javax.naming.Name;
import javax.naming.directory.ModificationItem;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.ldap.core.LdapOperations;
import org.springframework.ldap.support.LdapUtils;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

public class ModifyAttributesOperationExecutorTests {

	private LdapOperations ldapOperationsMock;

	@BeforeEach
	public void setUp() throws Exception {
		this.ldapOperationsMock = mock(LdapOperations.class);
	}

	@Test
	public void testPerformOperation() {
		ModificationItem[] expectedCompensatingItems = new ModificationItem[0];
		ModificationItem[] expectedActualItems = new ModificationItem[0];

		Name expectedDn = LdapUtils.newLdapName("cn=john doe");

		ModifyAttributesOperationExecutor tested = new ModifyAttributesOperationExecutor(this.ldapOperationsMock,
				expectedDn, expectedActualItems, expectedCompensatingItems);

		// Perform test
		tested.performOperation();

		verify(this.ldapOperationsMock).modifyAttributes(expectedDn, expectedActualItems);
	}

	@Test
	public void testCommit() {
		ModificationItem[] expectedCompensatingItems = new ModificationItem[0];
		ModificationItem[] expectedActualItems = new ModificationItem[0];

		Name expectedDn = LdapUtils.newLdapName("cn=john doe");

		ModifyAttributesOperationExecutor tested = new ModifyAttributesOperationExecutor(this.ldapOperationsMock,
				expectedDn, expectedActualItems, expectedCompensatingItems);

		// No operation here
		verifyNoMoreInteractions(this.ldapOperationsMock);

		// Perform test
		tested.commit();
	}

	@Test
	public void testRollback() {
		ModificationItem[] expectedCompensatingItems = new ModificationItem[0];
		ModificationItem[] expectedActualItems = new ModificationItem[0];

		Name expectedDn = LdapUtils.newLdapName("cn=john doe");

		ModifyAttributesOperationExecutor tested = new ModifyAttributesOperationExecutor(this.ldapOperationsMock,
				expectedDn, expectedActualItems, expectedCompensatingItems);

		// Perform test
		tested.rollback();

		verify(this.ldapOperationsMock).modifyAttributes(expectedDn, expectedCompensatingItems);
	}

}

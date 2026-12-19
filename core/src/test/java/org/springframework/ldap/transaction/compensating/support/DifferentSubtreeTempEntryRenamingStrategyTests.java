/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.transaction.compensating.support;

import javax.naming.Name;
import javax.naming.ldap.LdapName;

import org.junit.jupiter.api.Test;

import org.springframework.ldap.support.LdapUtils;

import static org.assertj.core.api.Assertions.assertThat;

public class DifferentSubtreeTempEntryRenamingStrategyTests {

	@Test
	public void testGetTemporaryName() {
		LdapName originalName = LdapUtils.newLdapName("cn=john doe, ou=somecompany, c=SE");
		DifferentSubtreeTempEntryRenamingStrategy tested = new DifferentSubtreeTempEntryRenamingStrategy(
				LdapUtils.newLdapName("ou=tempEntries"));

		int nextSequenceNo = tested.getNextSequenceNo();

		// Perform test
		Name result = tested.getTemporaryName(originalName);

		// Verify result
		assertThat(result.toString()).isEqualTo("cn=john doe" + nextSequenceNo + ",ou=tempEntries");
	}

}

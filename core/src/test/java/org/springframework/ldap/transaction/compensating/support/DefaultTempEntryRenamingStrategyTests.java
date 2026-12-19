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

public class DefaultTempEntryRenamingStrategyTests {

	@Test
	public void testGetTemporaryName() {
		LdapName expectedOriginalName = LdapUtils.newLdapName("cn=john doe, ou=somecompany, c=SE");
		DefaultTempEntryRenamingStrategy tested = new DefaultTempEntryRenamingStrategy();

		Name result = tested.getTemporaryName(expectedOriginalName);
		assertThat(result.toString()).isEqualTo("cn=john doe_temp,ou=somecompany,c=SE");
		assertThat(result).isNotSameAs(expectedOriginalName);
	}

	@Test
	public void testGetTemporaryDN_MultivalueDN() {
		LdapName expectedOriginalName = LdapUtils.newLdapName("cn=john doe+sn=doe, ou=somecompany, c=SE");
		DefaultTempEntryRenamingStrategy tested = new DefaultTempEntryRenamingStrategy();

		Name result = tested.getTemporaryName(expectedOriginalName);
		assertThat(result.toString()).isEqualTo("cn=john doe+sn=doe_temp,ou=somecompany,c=SE");
	}

}

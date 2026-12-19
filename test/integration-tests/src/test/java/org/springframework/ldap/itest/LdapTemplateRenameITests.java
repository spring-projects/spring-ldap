/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.itest;

import javax.naming.Name;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ldap.NameNotFoundException;
import org.springframework.ldap.core.DirContextAdapter;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.support.LdapUtils;
import org.springframework.test.context.ContextConfiguration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.fail;

/**
 * Tests the rename methods of LdapTemplate.
 *
 * We rely on that the bind, unbind and lookup methods work as they should - that should
 * be ok, since that is verified in a separate test class. *
 *
 * @author Ulrik Sandberg
 */
@ContextConfiguration(locations = { "/conf/ldapTemplateTestContext.xml" })
public class LdapTemplateRenameITests extends AbstractLdapTemplateIntegrationTests {

	@Autowired
	private LdapTemplate tested;

	private static String DN = "cn=Some Person6,ou=company1,ou=Sweden";

	private static String NEWDN = "cn=Some Person6,ou=company2,ou=Sweden";

	@BeforeEach
	public void prepareTestedInstance() throws Exception {
		DirContextAdapter adapter = new DirContextAdapter();
		adapter.setAttributeValues("objectclass", new String[] { "top", "person" });
		adapter.setAttributeValue("cn", "Some Person6");
		adapter.setAttributeValue("sn", "Person6");
		adapter.setAttributeValue("description", "Some description");

		this.tested.bind(DN, adapter, null);
	}

	@AfterEach
	public void cleanup() throws Exception {
		this.tested.unbind(NEWDN);
		this.tested.unbind(DN);
	}

	@Test
	public void testRename() {
		this.tested.rename(DN, NEWDN);

		verifyDeleted(LdapUtils.newLdapName(DN));
		verifyBoundCorrectData();
	}

	@Test
	public void testRename_LdapName() throws Exception {
		Name oldDn = LdapUtils.newLdapName(DN);
		Name newDn = LdapUtils.newLdapName(NEWDN);
		this.tested.rename(oldDn, newDn);

		verifyDeleted(oldDn);
		verifyBoundCorrectData();
	}

	private void verifyDeleted(Name dn) {
		try {
			this.tested.lookup(dn);
			fail("Expected entry '" + dn + "' to be non-existent");
		}
		catch (NameNotFoundException expected) {
			// expected
		}
	}

	private void verifyBoundCorrectData() {
		DirContextAdapter result = (DirContextAdapter) this.tested.lookup(NEWDN);
		assertThat(result.getStringAttribute("cn")).isEqualTo("Some Person6");
		assertThat(result.getStringAttribute("sn")).isEqualTo("Person6");
		assertThat(result.getStringAttribute("description")).isEqualTo("Some description");
	}

}

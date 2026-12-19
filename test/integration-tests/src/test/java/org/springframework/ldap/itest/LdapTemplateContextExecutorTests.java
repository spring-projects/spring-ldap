/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.itest;

import javax.naming.NamingException;
import javax.naming.directory.DirContext;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ldap.core.ContextExecutor;
import org.springframework.ldap.core.DirContextAdapter;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.test.context.ContextConfiguration;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for LdapTemplate's context executor methods.
 *
 * @author Mattias Hellborg Arthursson
 */
@ContextConfiguration(locations = { "/conf/ldapTemplateTestContext.xml" })
public class LdapTemplateContextExecutorTests extends AbstractLdapTemplateIntegrationTests {

	@Autowired
	private LdapTemplate tested;

	@Test
	public void testLookupLink() {
		ContextExecutor executor = new ContextExecutor() {
			public Object executeWithContext(DirContext ctx) throws NamingException {
				return ctx.lookupLink("cn=Some Person,ou=company1,ou=Sweden");
			}
		};

		Object object = this.tested.executeReadOnly(executor);
		assertThat(object instanceof DirContextAdapter).as("Should be a DirContextAdapter").isTrue();
	}

}

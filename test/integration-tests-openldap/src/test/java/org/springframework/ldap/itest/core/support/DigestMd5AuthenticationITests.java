/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.itest.core.support;

import javax.naming.directory.DirContext;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.ClassPathResource;
import org.springframework.ldap.core.ContextSource;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.support.LdapUtils;
import org.springframework.ldap.test.LdapTestUtils;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration test to verify DIGEST-MD5 authentication support.
 *
 * @author Marvin S. Addison
 */
@ExtendWith(SpringExtension.class)
@ContextConfiguration(locations = { "/conf/ldapTemplateDigestMd5TestContext.xml" })
public class DigestMd5AuthenticationITests {

	@Autowired
	private LdapTemplate ldapTemplate;

	@Autowired
	@Qualifier("populateContextSource")
	private ContextSource contextSource;

	@BeforeEach
	public void prepareTestedInstance() throws Exception {
		LdapTestUtils.cleanAndSetup(this.contextSource, LdapUtils.newLdapName("ou=People"),
				new ClassPathResource("/setup_data.ldif"));
	}

	@AfterEach
	public void cleanup() throws Exception {
		LdapTestUtils.clearSubContexts(this.contextSource, LdapUtils.newLdapName("ou=People"));
	}

	@Test
	public void testAuthenticate() {
		DirContext ctxt = this.ldapTemplate.getContextSource().getContext("some.person1", "password");
		assertThat(ctxt).isNotNull();
	}

}

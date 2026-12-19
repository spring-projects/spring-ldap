/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.itest.core.support;

import javax.naming.NamingException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ldap.core.support.LdapContextSource;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Advanced integration tests for LdapContextSource.
 *
 * @author Mattias Hellborg Arthursson
 */
@ExtendWith(SpringExtension.class)
@ContextConfiguration(locations = { "/conf/ldapContextSourceTestContext.xml" })
public class LdapContextSourceMultiServerIntegrationTests {

	@Autowired
	private LdapContextSource tested;

	@Test
	public void testUrls() throws NamingException {
		String[] urls = this.tested.getUrls();
		String string = this.tested.assembleProviderUrlString(urls);

		assertThat(string).isEqualTo("ldap://127.0.0.1:389 ldap://127.0.0.2:389");
	}

}

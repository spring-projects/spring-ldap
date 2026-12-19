/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.core.support;

import javax.naming.InvalidNameException;
import javax.naming.ldap.LdapName;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Mattias Hellborg Arthursson
 */
public class AbstractContextSourceTests {

	@Test
	public void testFormatForUrlNormal() throws InvalidNameException {
		LdapName ldapName = new LdapName("dc=261consulting, dc=com");

		String result = AbstractContextSource.formatForUrl(ldapName);
		assertThat(result).isEqualTo("dc=261consulting,dc=com");
	}

	@Test
	public void testFormatForUrlNormalWithQuestionMark() throws InvalidNameException {
		LdapName ldapName = new LdapName("dc=261consulting?, dc=com");

		String result = AbstractContextSource.formatForUrl(ldapName);
		assertThat(result).isEqualTo("dc=261consulting%3F,dc=com");
	}

	@Test
	public void testFormatForUrlWithSpace() throws InvalidNameException {
		LdapName ldapName = new LdapName("ou=some department, dc=261consulting, dc=com");

		String result = AbstractContextSource.formatForUrl(ldapName);
		assertThat(result).isEqualTo("ou=some%20department,dc=261consulting,dc=com");
	}

	@Test
	public void testFormatForUrlEmpty() throws InvalidNameException {
		LdapName ldapName = new LdapName("");

		String result = AbstractContextSource.formatForUrl(ldapName);
		assertThat(result).isEqualTo("");
	}

}

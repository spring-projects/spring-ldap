/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.itest.filter;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.core.support.CountNameClassPairCallbackHandler;
import org.springframework.ldap.filter.Filter;
import org.springframework.ldap.filter.HardcodedFilter;
import org.springframework.ldap.itest.AbstractLdapTemplateIntegrationTests;
import org.springframework.ldap.support.LdapUtils;
import org.springframework.test.context.ContextConfiguration;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Mattias Hellborg Arthursson
 */
@ContextConfiguration(locations = { "/conf/hardcodedFilterTestContext.xml", "/conf/ldapTemplateTestContext.xml" })
public class HardcodedFilterIntegrationTests extends AbstractLdapTemplateIntegrationTests {

	@Autowired
	private DummyFilterConsumer dummyFilterConsumer;

	@Autowired
	private LdapTemplate ldapTemplate;

	@Test
	public void verifyThatFilterEditorWorks() {
		Filter filter = this.dummyFilterConsumer.getFilter();
		assertThat(filter instanceof HardcodedFilter).isTrue();
		assertThat(filter.toString()).isEqualTo("(&(objectclass=person)(!(objectclass=computer))");
	}

	@Test
	public void verifyThatWildcardsAreUnescaped() {
		HardcodedFilter filter = new HardcodedFilter("cn=Some*");
		CountNameClassPairCallbackHandler handler = new CountNameClassPairCallbackHandler();
		this.ldapTemplate.search(LdapUtils.emptyLdapName(), filter.encode(), handler);
		int hits = handler.getNoOfRows();
		assertThat(hits > 1).isTrue();
	}

}

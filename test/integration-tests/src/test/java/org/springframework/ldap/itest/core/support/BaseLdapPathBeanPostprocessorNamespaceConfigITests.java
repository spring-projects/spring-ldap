/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.itest.core.support;

import org.junit.jupiter.api.Test;

import org.springframework.context.support.ClassPathXmlApplicationContext;
import org.springframework.ldap.core.DistinguishedName;
import org.springframework.ldap.support.LdapUtils;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for
 * {@link org.springframework.ldap.core.support.BaseLdapPathBeanPostProcessor}.
 *
 * @author Mattias Hellborg Arthursson
 */
public class BaseLdapPathBeanPostprocessorNamespaceConfigITests {

	@Test
	public void testPostProcessBeforeInitializationWithNamespaceConfig() throws Exception {
		ClassPathXmlApplicationContext ctx = new ClassPathXmlApplicationContext(
				"/conf/baseLdapPathPostProcessorNamespaceTestContext.xml");
		DummyBaseLdapPathAware tested = ctx.getBean(DummyBaseLdapPathAware.class);

		DistinguishedName base = tested.getBase();
		assertThat(base).isNotNull();
		assertThat(base).isEqualTo(new DistinguishedName("dc=jayway,dc=se"));

		DummyBaseLdapNameAware otherTested = ctx.getBean(DummyBaseLdapNameAware.class);
		assertThat(otherTested.getBaseLdapPath()).isEqualTo(LdapUtils.newLdapName("dc=jayway,dc=se"));
	}

	@Test
	public void testPostProcessBeforeInitializationWithNamespaceConfigAndPooling() throws Exception {
		ClassPathXmlApplicationContext ctx = new ClassPathXmlApplicationContext(
				"/conf/baseLdapPathPostProcessorPoolingNamespaceTestContext.xml");
		DummyBaseLdapPathAware tested = ctx.getBean(DummyBaseLdapPathAware.class);

		DistinguishedName base = tested.getBase();
		assertThat(base).isNotNull();
		assertThat(base).isEqualTo(new DistinguishedName("dc=jayway,dc=se"));

		DummyBaseLdapNameAware otherTested = ctx.getBean(DummyBaseLdapNameAware.class);
		assertThat(otherTested.getBaseLdapPath()).isEqualTo(LdapUtils.newLdapName("dc=jayway,dc=se"));
	}

}

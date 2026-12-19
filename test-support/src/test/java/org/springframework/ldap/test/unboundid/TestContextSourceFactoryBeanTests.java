/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.test.unboundid;

import java.util.List;

import javax.naming.NamingException;
import javax.naming.directory.Attributes;

import org.junit.jupiter.api.AutoClose;
import org.junit.jupiter.api.Test;

import org.springframework.context.support.ClassPathXmlApplicationContext;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.query.LdapQueryBuilder;

import static org.assertj.core.api.Assertions.assertThat;

class TestContextSourceFactoryBeanTests {

	@AutoClose
	ClassPathXmlApplicationContext ctx;

	@Test
	void testServerStartup() {
		this.ctx = new ClassPathXmlApplicationContext("/applicationContext-testContextSource.xml");
		LdapTemplate ldapTemplate = this.ctx.getBean(LdapTemplate.class);
		assertThat(ldapTemplate).isNotNull();

		List<String> list = ldapTemplate.search(LdapQueryBuilder.query().where("objectclass").is("person"),
				this::commonNameAttribute);
		assertThat(list).hasSize(5);
	}

	private String commonNameAttribute(Attributes attrs) throws NamingException {
		return (String) attrs.get("cn").get();
	}

}

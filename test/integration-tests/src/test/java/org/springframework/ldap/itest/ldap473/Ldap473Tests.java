/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.itest.ldap473;

import javax.naming.directory.DirContext;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.ldap.core.ContextSource;
import org.springframework.ldap.core.support.LdapContextSource;
import org.springframework.ldap.test.EmbeddedLdapServerFactoryBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Eddú Meléndez
 */
@ExtendWith(SpringExtension.class)
public class Ldap473Tests {

	@Autowired
	private ContextSource contextSource;

	@Test
	public void anonymous() {
		DirContext readOnlyContext = this.contextSource.getReadOnlyContext();
		assertThat(readOnlyContext).isNotNull();
	}

	@Configuration
	static class ContextSourceConfig {

		@Bean
		ContextSource contextSource() {
			LdapContextSource contextSource = new LdapContextSource();
			contextSource.setUrl("ldap://localhost:9322");
			contextSource.setUserDn(null);
			contextSource.setPassword(null);
			return contextSource;
		}

	}

	@Configuration
	static class EmbeddedLdapConfig {

		@Bean
		EmbeddedLdapServerFactoryBean embeddedLdapServer() {
			EmbeddedLdapServerFactoryBean embeddedLdapServer = new EmbeddedLdapServerFactoryBean();
			embeddedLdapServer.setPartitionName("example");
			embeddedLdapServer.setPartitionSuffix("dc=261consulting,dc=com");
			embeddedLdapServer.setPort(9322);
			return embeddedLdapServer;
		}

	}

}

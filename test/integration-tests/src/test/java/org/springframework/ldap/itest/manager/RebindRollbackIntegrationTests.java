/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.itest.manager;

import javax.naming.directory.Attributes;
import javax.naming.directory.BasicAttribute;
import javax.naming.directory.BasicAttributes;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.core.support.LdapContextSource;
import org.springframework.ldap.test.unboundid.EmbeddedLdapServer;
import org.springframework.ldap.transaction.compensating.manager.ContextSourceTransactionManager;
import org.springframework.ldap.transaction.compensating.manager.TransactionAwareContextSourceProxy;
import org.springframework.ldap.transaction.compensating.support.DefaultTempEntryRenamingStrategy;
import org.springframework.transaction.support.TransactionTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/**
 * Verifies that a rebind whose bind step (or rename step) fails inside a compensating
 * transaction leaves the directory as it was before the transaction started.
 */
class RebindRollbackIntegrationTests {

	private static final String DN = "cn=John Doe";

	// DefaultTempEntryRenamingStrategy appends "_temp" to the leftmost RDN value
	private static final String TEMP_DN = "cn=John Doe_temp";

	private EmbeddedLdapServer server;

	private LdapTemplate ldapTemplate;

	private TransactionTemplate tx;

	@BeforeEach
	void setUp() throws Exception {
		this.server = EmbeddedLdapServer.withPartitionSuffix("dc=example,dc=org").port(10389).build();
		this.server.start();

		LdapContextSource contextSource = new LdapContextSource();
		contextSource.setUrl("ldap://localhost:10389");
		contextSource.setBase("dc=example,dc=org");
		contextSource.setUserDn("uid=admin,ou=system");
		contextSource.setPassword("secret");
		contextSource.afterPropertiesSet();
		this.ldapTemplate = new LdapTemplate(new TransactionAwareContextSourceProxy(contextSource));

		ContextSourceTransactionManager txManager = new ContextSourceTransactionManager();
		txManager.setContextSource(contextSource);
		txManager.setRenamingStrategy(new DefaultTempEntryRenamingStrategy());
		txManager.afterPropertiesSet();
		this.tx = new TransactionTemplate(txManager);
	}

	@AfterEach
	void tearDown() {
		this.server.close();
	}

	@Test
	void failedBindAfterRenameIsRolledBack() throws Exception {
		this.ldapTemplate.bind(DN, null, person("Doe"));

		// a person entry without the required "sn" attribute violates the schema
		Attributes invalid = person(null);

		assertThatExceptionOfType(RuntimeException.class)
			.isThrownBy(() -> this.tx.executeWithoutResult((status) -> this.ldapTemplate.rebind(DN, null, invalid)));

		assertThat(this.ldapTemplate.lookup(DN, (Attributes a) -> a)).isNotNull();
		assertThat(this.ldapTemplate.lookup(DN, (Attributes a) -> a).get("sn").get()).isEqualTo("Doe");
		assertThatExceptionOfType(org.springframework.ldap.NameNotFoundException.class)
			.isThrownBy(() -> this.ldapTemplate.lookup(TEMP_DN));
	}

	@Test
	void rebindWithPreexistingTemporaryEntryLeavesBothEntriesUntouched() throws Exception {
		this.ldapTemplate.bind(DN, null, person("Doe"));
		this.ldapTemplate.bind(TEMP_DN, null, person("Attacker"));

		assertThatExceptionOfType(RuntimeException.class).isThrownBy(
				() -> this.tx.executeWithoutResult((status) -> this.ldapTemplate.rebind(DN, null, person("New"))));

		assertThat(this.ldapTemplate.lookup(DN, (Attributes a) -> a).get("sn").get()).isEqualTo("Doe");
		assertThat(this.ldapTemplate.lookup(TEMP_DN, (Attributes a) -> a).get("sn").get()).isEqualTo("Attacker");
	}

	private static Attributes person(String sn) {
		BasicAttributes person = new BasicAttributes("objectClass", "person", true);
		person.put(new BasicAttribute("cn", "John Doe"));
		if (sn != null) {
			person.put(new BasicAttribute("sn", sn));
		}
		return person;
	}

}

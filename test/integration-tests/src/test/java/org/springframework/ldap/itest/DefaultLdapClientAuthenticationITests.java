/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.itest;

import javax.naming.NamingException;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.dao.IncorrectResultSizeDataAccessException;
import org.springframework.ldap.AuthenticationException;
import org.springframework.ldap.core.AuthenticatedLdapEntryContextCallback;
import org.springframework.ldap.core.DirContextAdapter;
import org.springframework.ldap.core.DirContextOperations;
import org.springframework.ldap.core.LdapClient;
import org.springframework.ldap.core.support.LookupAttemptingCallback;
import org.springframework.ldap.filter.AndFilter;
import org.springframework.ldap.filter.EqualsFilter;
import org.springframework.ldap.query.LdapQuery;
import org.springframework.ldap.query.LdapQueryBuilder;
import org.springframework.ldap.support.LdapUtils;
import org.springframework.test.context.ContextConfiguration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/**
 * Tests for {@link LdapClient}'s authenticate methods.
 *
 * @author Josh Cummings
 */
@ContextConfiguration(locations = { "/conf/ldapClientTestContext.xml" })
public class DefaultLdapClientAuthenticationITests extends AbstractLdapTemplateIntegrationTests {

	@Autowired
	private LdapClient tested;

	@Test
	@NoAdTests
	public void testAuthenticate() {
		AndFilter filter = new AndFilter();
		filter.and(new EqualsFilter("objectclass", "person")).and(new EqualsFilter("uid", "some.person3"));
		LdapQuery query = LdapQueryBuilder.query().base(LdapUtils.emptyLdapName()).filter(filter);
		this.tested.authenticate().query(query).password("password").execute();
	}

	@Test
	@NoAdTests
	public void testAuthenticateWithLdapQuery() {
		AndFilter filter = new AndFilter();
		filter.and(new EqualsFilter("objectclass", "person")).and(new EqualsFilter("uid", "some.person3"));
		LdapQuery query = LdapQueryBuilder.query().where("objectclass").is("person").and("uid").is("some.person3");
		this.tested.authenticate().query(query).password("password").execute();
	}

	@Test
	@NoAdTests
	public void testAuthenticateWithInvalidPassword() {
		AndFilter filter = new AndFilter();
		filter.and(new EqualsFilter("objectclass", "person")).and(new EqualsFilter("uid", "some.person3"));
		LdapQuery query = LdapQueryBuilder.query().filter(filter);
		assertThatExceptionOfType(AuthenticationException.class)
			.isThrownBy(() -> this.tested.authenticate().query(query).password("invalidpassword").execute());
	}

	@Test
	@NoAdTests
	public void testAuthenticateWithLdapQueryAndInvalidPassword() {
		AndFilter filter = new AndFilter();
		filter.and(new EqualsFilter("objectclass", "person")).and(new EqualsFilter("uid", "some.person3"));
		LdapQuery query = LdapQueryBuilder.query().where("objectclass").is("person").and("uid").is("some.person3");
		assertThatExceptionOfType(AuthenticationException.class)
			.isThrownBy(() -> this.tested.authenticate().query(query).password("invalidpassword").execute());
	}

	@Test
	@NoAdTests
	public void testAuthenticateWithLookupOperationPerformedOnAuthenticatedContext() {
		AndFilter filter = new AndFilter();
		filter.and(new EqualsFilter("objectclass", "person")).and(new EqualsFilter("uid", "some.person3"));
		LdapQuery query = LdapQueryBuilder.query().filter(filter);
		AuthenticatedLdapEntryContextCallback contextCallback = (ctx, entry) -> {
			try {
				DirContextAdapter adapter = (DirContextAdapter) ctx.lookup(entry.getRelativeDn());
				assertThat(adapter.getStringAttribute("cn")).isEqualTo("Some Person3");
			}
			catch (NamingException ex) {
				throw new RuntimeException("Failed to lookup " + entry.getRelativeDn(), ex);
			}
		};
		this.tested.authenticate().query(query).password("password").execute((ctx, entry) -> {
			contextCallback.executeWithContext(ctx, entry);
			return null;
		});
	}

	@Test
	@NoAdTests
	public void testAuthenticateWithLdapQueryAndMapper() {
		LdapQuery query = LdapQueryBuilder.query().where("objectclass").is("person").and("uid").is("some.person3");
		DirContextOperations ctx = this.tested.authenticate()
			.query(query)
			.password("password")
			.execute(new LookupAttemptingCallback());

		assertThat(ctx).isNotNull();
		assertThat(ctx.getStringAttribute("uid")).isEqualTo("some.person3");
	}

	@Test
	@NoAdTests
	public void testAuthenticateWithLdapQueryAndMapperAndInvalidPassword() {
		LdapQuery query = LdapQueryBuilder.query().where("objectclass").is("person").and("uid").is("some.person3");
		assertThatExceptionOfType(AuthenticationException.class).isThrownBy(() -> this.tested.authenticate()
			.query(query)
			.password("invalidpassword")
			.execute(new LookupAttemptingCallback()));
	}

	@Test
	@NoAdTests
	public void testAuthenticateWithInvalidPasswordAndCollectedException() {
		AndFilter filter = new AndFilter();
		filter.and(new EqualsFilter("objectclass", "person")).and(new EqualsFilter("uid", "some.person3"));
		LdapQuery query = LdapQueryBuilder.query().filter(filter);
		assertThatExceptionOfType(AuthenticationException.class)
			.isThrownBy(() -> this.tested.authenticate().query(query).password("invalidpassword").execute());
	}

	@Test
	@NoAdTests
	public void testAuthenticateWithFilterThatDoesNotMatchAnything() {
		AndFilter filter = new AndFilter();
		filter.and(new EqualsFilter("objectclass", "person"))
			.and(new EqualsFilter("uid", "some.person.that.isnt.there"));
		LdapQuery query = LdapQueryBuilder.query().filter(filter);
		assertThatExceptionOfType(EmptyResultDataAccessException.class)
			.isThrownBy(() -> this.tested.authenticate().query(query).password("password").execute());
	}

	@Test
	@NoAdTests
	public void testAuthenticateWithFilterThatMatchesSeveralEntries() {
		AndFilter filter = new AndFilter();
		filter.and(new EqualsFilter("objectclass", "person")).and(new EqualsFilter("cn", "Some Person"));
		LdapQuery query = LdapQueryBuilder.query().filter(filter);
		assertThatExceptionOfType(IncorrectResultSizeDataAccessException.class)
			.isThrownBy(() -> this.tested.authenticate().query(query).password("password").execute());
	}

	@Test
	@NoAdTests
	public void testLookupAttemptingCallback() {
		AndFilter filter = new AndFilter();
		filter.and(new EqualsFilter("objectclass", "person")).and(new EqualsFilter("uid", "some.person3"));
		LdapQuery query = LdapQueryBuilder.query().filter(filter);
		LookupAttemptingCallback callback = new LookupAttemptingCallback();
		this.tested.authenticate().query(query).password("password").execute(callback);
	}

}

/*
 * Copyright 2006-present the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.springframework.ldap.core.support;

import javax.naming.Context;
import javax.naming.Name;
import javax.naming.NamingEnumeration;
import javax.naming.directory.BasicAttributes;
import javax.naming.directory.SearchControls;
import javax.naming.directory.SearchResult;
import javax.naming.ldap.LdapContext;
import javax.naming.ldap.StartTlsRequest;
import javax.naming.ldap.StartTlsResponse;
import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.SSLSocketFactory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.ldap.AuthenticationException;
import org.springframework.ldap.core.DirContextAdapter;
import org.springframework.ldap.core.LdapClient;
import org.springframework.ldap.query.LdapQuery;
import org.springframework.ldap.query.LdapQueryBuilder;
import org.springframework.ldap.support.LdapUtils;

import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.withSettings;

/**
 * {@link LdapClient#authenticate()} must verify the credentials of the user even when the
 * context source uses {@link ExternalTlsDirContextAuthenticationStrategy}.
 */
public class AbstractContextSourceLdapClientAuthenticationTests {

	private final LdapContext ctx = mock(LdapContext.class);

	private final StartTlsResponse tls = mock(StartTlsResponse.class);

	private LdapClient client;

	@BeforeEach
	public void setUp() throws Exception {
		given(this.ctx.extendedOperation(any(StartTlsRequest.class))).willReturn(this.tls);
		Object found = new DirContextAdapter(new BasicAttributes(), LdapUtils.newLdapName("cn=john doe"),
				LdapUtils.newLdapName("dc=jayway, dc=se"));
		NamingEnumeration<SearchResult> results = mock(NamingEnumeration.class);
		given(results.hasMore()).willReturn(true, false);
		given(results.next()).willReturn(new SearchResult("", found, new BasicAttributes()));
		given(this.ctx.search(any(Name.class), anyString(), any(SearchControls.class))).willReturn(results);

		ExternalTlsDirContextAuthenticationStrategy strategy = new ExternalTlsDirContextAuthenticationStrategy();
		strategy.setSslSocketFactory(mock(SSLSocketFactory.class));
		strategy.setHostnameVerifier(mock(HostnameVerifier.class));
		LdapContextSource source = mock(LdapContextSource.class,
				withSettings().useConstructor().defaultAnswer(CALLS_REAL_METHODS));
		doReturn(this.ctx).when(source).getDirContextInstance(any());
		source.setUrl("ldap://localhost:389");
		source.setAuthenticationStrategy(strategy);
		source.afterPropertiesSet();
		this.client = LdapClient.create(source);
	}

	@Test
	public void authenticateWhenExternalTlsAndServerRejectsPasswordThenAuthenticationException() throws Exception {
		given(this.ctx.lookup("")).willThrow(new javax.naming.AuthenticationException("invalid credentials"));
		LdapQuery query = LdapQueryBuilder.query().filter("(ou=somevalue)");

		assertThatExceptionOfType(AuthenticationException.class)
			.isThrownBy(() -> this.client.authenticate().query(query).password("wrong-password").execute());

		verify(this.ctx).addToEnvironment(Context.SECURITY_CREDENTIALS, "wrong-password");
	}

	@Test
	public void authenticateWhenExternalTlsAndNoPasswordThenAuthenticationException() throws Exception {
		LdapQuery query = LdapQueryBuilder.query().filter("(ou=somevalue)");

		assertThatExceptionOfType(AuthenticationException.class)
			.isThrownBy(() -> this.client.authenticate().query(query).execute());
	}

}

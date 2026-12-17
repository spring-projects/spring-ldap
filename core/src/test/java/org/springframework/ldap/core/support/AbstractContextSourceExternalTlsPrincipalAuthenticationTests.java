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

import java.util.Hashtable;

import javax.naming.Context;
import javax.naming.ldap.LdapContext;
import javax.naming.ldap.StartTlsRequest;
import javax.naming.ldap.StartTlsResponse;
import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.SSLSocketFactory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;

import org.springframework.ldap.AuthenticationException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.withSettings;

/**
 * Principal authentication ({@link AbstractContextSource#getContext(String, String)})
 * must verify credentials even when the context source uses
 * {@link ExternalTlsDirContextAuthenticationStrategy}, while the contexts the source
 * itself uses ({@code getReadWriteContext()}) keep using the configured strategy.
 */
public class AbstractContextSourceExternalTlsPrincipalAuthenticationTests {

	private static final String USER = "uid=user,ou=people,dc=example,dc=com";

	private final LdapContext ctx = mock(LdapContext.class);

	private final StartTlsResponse tls = mock(StartTlsResponse.class);

	private final SSLSocketFactory socketFactory = mock(SSLSocketFactory.class);

	private final HostnameVerifier hostnameVerifier = mock(HostnameVerifier.class);

	@BeforeEach
	public void stubStartTls() throws Exception {
		given(this.ctx.extendedOperation(any(StartTlsRequest.class))).willReturn(this.tls);
	}

	@Test
	public void getContextWhenExternalTlsThenPasswordIsOnlySentAfterStartTls() throws Exception {
		LdapContextSource source = contextSource(new ExternalTlsDirContextAuthenticationStrategy());

		source.getContext(USER, "correct-horse");

		InOrder inOrder = inOrder(this.tls, this.ctx);
		inOrder.verify(this.tls).negotiate(this.socketFactory);
		inOrder.verify(this.ctx).addToEnvironment(Context.SECURITY_CREDENTIALS, "correct-horse");
		inOrder.verify(this.ctx).lookup("");
		verify(this.ctx, never()).addToEnvironment(Context.SECURITY_AUTHENTICATION, "EXTERNAL");
	}

	@Test
	public void getContextWhenExternalTlsThenTlsSettingsAreKept() throws Exception {
		LdapContextSource source = contextSource(new ExternalTlsDirContextAuthenticationStrategy());

		source.getContext(USER, "correct-horse");

		verify(this.tls).setHostnameVerifier(this.hostnameVerifier);
		verify(this.tls).negotiate(this.socketFactory);
	}

	@Test
	public void getContextWhenExternalTlsAndEmptyPasswordThenRejected() throws Exception {
		LdapContextSource source = contextSource(new ExternalTlsDirContextAuthenticationStrategy());

		assertThatExceptionOfType(AuthenticationException.class).isThrownBy(() -> source.getContext(USER, ""));
	}

	@Test
	public void getReadWriteContextWhenExternalTlsThenStillUsesExternal() throws Exception {
		LdapContextSource source = contextSource(new ExternalTlsDirContextAuthenticationStrategy());

		source.getReadWriteContext();

		verify(this.tls).negotiate(this.socketFactory);
		verify(this.ctx).addToEnvironment(Context.SECURITY_AUTHENTICATION, "EXTERNAL");
		verify(this.ctx, never()).addToEnvironment(eq(Context.SECURITY_CREDENTIALS), any());
	}

	@Test
	public void getContextWhenDefaultTlsThenUnchanged() throws Exception {
		LdapContextSource source = contextSource(new DefaultTlsDirContextAuthenticationStrategy());

		source.getContext(USER, "correct-horse");

		verify(this.ctx).addToEnvironment(Context.SECURITY_PRINCIPAL, USER);
		verify(this.ctx).addToEnvironment(Context.SECURITY_CREDENTIALS, "correct-horse");
		verify(this.ctx, never()).addToEnvironment(Context.SECURITY_AUTHENTICATION, "EXTERNAL");
	}

	@Test
	public void getContextWhenOtherStrategyThenStrategyUsedForPrincipals() throws Exception {
		DirContextAuthenticationStrategy strategy = mock(DirContextAuthenticationStrategy.class);
		LdapContextSource source = contextSource();
		source.setAuthenticationStrategy(strategy);
		source.afterPropertiesSet();

		source.getContext(USER, "correct-horse");

		verify(strategy).processContextAfterCreation(any(), eq(USER), eq("correct-horse"));
	}

	@Test
	public void setAuthenticationStrategyWhenNullThenException() throws Exception {
		LdapContextSource source = contextSource();

		assertThatExceptionOfType(IllegalArgumentException.class)
			.isThrownBy(() -> source.setAuthenticationStrategy(null));
	}

	@Test
	public void getContextWhenPooledThenPoolingDisabledButServiceContextsStillPooled() throws Exception {
		LdapContextSource source = contextSource();
		source.setPooled(true);
		source.afterPropertiesSet();

		source.getContext(USER, "correct-horse");
		source.getReadWriteContext();

		ArgumentCaptor<Hashtable<String, Object>> envs = ArgumentCaptor.forClass(Hashtable.class);
		verify(source, times(2)).getDirContextInstance(envs.capture());
		assertThat(envs.getAllValues().get(0)).doesNotContainKey(AbstractContextSource.SUN_LDAP_POOLING_FLAG);
		assertThat(envs.getAllValues().get(1)).containsEntry(AbstractContextSource.SUN_LDAP_POOLING_FLAG, "true");
	}

	@Test
	public void getContextWhenSubclassOverridesAuthenticatedEnvironmentThenHookIsCalled() throws Exception {
		LdapContextSource source = contextSource();
		source.afterPropertiesSet();

		source.getContext(USER, "correct-horse");
		source.getReadWriteContext();

		verify(source).setupAuthenticatedEnvironment(any(), eq(USER), eq("correct-horse"));
		verify(source, times(2)).setupAuthenticatedEnvironment(any(), any(), any());
	}

	private LdapContextSource contextSource(AbstractTlsDirContextAuthenticationStrategy strategy) throws Exception {
		strategy.setSslSocketFactory(this.socketFactory);
		strategy.setHostnameVerifier(this.hostnameVerifier);
		LdapContextSource source = contextSource();
		source.setAuthenticationStrategy(strategy);
		source.afterPropertiesSet();
		return source;
	}

	/**
	 * A source whose contexts are {@link #ctx}. It is a mock that runs the real
	 * constructor and methods, so that the context source's inner classes call back into
	 * the mock and not into a copy (which a spy would make).
	 */
	private LdapContextSource contextSource() throws Exception {
		LdapContextSource source = mock(LdapContextSource.class,
				withSettings().useConstructor().defaultAnswer(CALLS_REAL_METHODS));
		doReturn(this.ctx).when(source).getDirContextInstance(any());
		source.setUrl("ldap://localhost:389");
		return source;
	}

}

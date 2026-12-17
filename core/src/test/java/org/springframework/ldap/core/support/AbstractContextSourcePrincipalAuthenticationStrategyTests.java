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

import javax.naming.ldap.LdapContext;
import javax.naming.ldap.StartTlsRequest;
import javax.naming.ldap.StartTlsResponse;
import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.SSLSocketFactory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.withSettings;

/**
 * Tests for {@link AbstractContextSource#setPrincipalAuthenticationStrategy} and for the
 * warning of {@link ExternalTlsDirContextAuthenticationStrategy} about a user DN.
 */
public class AbstractContextSourcePrincipalAuthenticationStrategyTests {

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
	public void getReadWriteContextWhenExternalTlsAndUserDnThenWarnsOnce() throws Exception {
		Logger logger = mock(Logger.class);
		ExternalTlsDirContextAuthenticationStrategy strategy = externalTlsLoggingTo(logger);
		LdapContextSource source = contextSource(strategy);
		source.setUserDn(USER);
		source.setPassword("ignored");
		source.afterPropertiesSet();

		source.getReadWriteContext();
		source.getReadWriteContext();

		verify(logger, times(1)).warn(contains("ignores it"));
	}

	@Test
	public void getReadWriteContextWhenExternalTlsAndNoUserDnThenDoesNotWarn() throws Exception {
		Logger logger = mock(Logger.class);
		ExternalTlsDirContextAuthenticationStrategy strategy = externalTlsLoggingTo(logger);
		LdapContextSource source = contextSource(strategy);

		source.getReadWriteContext();

		verify(logger, never()).warn(anyString());
	}

	@Test
	public void getContextWhenPrincipalStrategySetBeforeAuthenticationStrategyThenPrincipalStrategyUsed()
			throws Exception {
		DefaultTlsDirContextAuthenticationStrategy principal = spy(new DefaultTlsDirContextAuthenticationStrategy());
		LdapContextSource source = contextSource();
		source.setPrincipalAuthenticationStrategy(principal);
		source.setAuthenticationStrategy(new ExternalTlsDirContextAuthenticationStrategy());

		source.afterPropertiesSet();

		source.getContext(USER, "correct-horse");

		verify(principal).applyAuthentication(any(), eq(USER), eq("correct-horse"));
	}

	@Test
	public void getContextWhenPrincipalStrategySetAfterAuthenticationStrategyThenPrincipalStrategyUsed()
			throws Exception {
		DefaultTlsDirContextAuthenticationStrategy principal = spy(new DefaultTlsDirContextAuthenticationStrategy());
		LdapContextSource source = contextSource();
		source.setAuthenticationStrategy(new ExternalTlsDirContextAuthenticationStrategy());
		source.setPrincipalAuthenticationStrategy(principal);

		source.afterPropertiesSet();

		source.getContext(USER, "correct-horse");

		verify(principal).applyAuthentication(any(), eq(USER), eq("correct-horse"));
	}

	@Test
	public void setPrincipalAuthenticationStrategyWhenExternalTlsThenException() throws Exception {
		LdapContextSource source = contextSource();

		assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(
				() -> source.setPrincipalAuthenticationStrategy(new ExternalTlsDirContextAuthenticationStrategy()));
	}

	private static ExternalTlsDirContextAuthenticationStrategy externalTlsLoggingTo(Logger logger) {
		try (MockedStatic<LoggerFactory> loggerFactory = mockStatic(LoggerFactory.class)) {
			loggerFactory.when(() -> LoggerFactory.getLogger(ExternalTlsDirContextAuthenticationStrategy.class))
				.thenReturn(logger);
			return new ExternalTlsDirContextAuthenticationStrategy();
		}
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

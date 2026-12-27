/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.pool2.factory;

import java.util.concurrent.atomic.AtomicReference;

import javax.naming.NamingException;
import javax.naming.directory.DirContext;
import javax.naming.ldap.Control;
import javax.naming.ldap.LdapContext;
import javax.naming.ldap.PagedResultsControl;
import javax.naming.ldap.StartTlsRequest;

import org.junit.jupiter.api.Test;

import org.springframework.ldap.pool2.AbstractPoolTestCase;
import org.springframework.ldap.pool2.MutableDelegatingLdapContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/**
 * Unit tests for the MutablePoolingContextSource class.
 *
 * @author Ulrik Sandberg
 * @author Anindya Chatterjee
 */
public class MutablePooledContextSourceTests extends AbstractPoolTestCase {

	@Test
	public void testGetReadOnlyLdapContext() throws Exception {

		given(contextSourceMock.getReadOnlyContext()).willReturn(ldapContextMock);

		final MutablePooledContextSource poolingContextSource = new MutablePooledContextSource(null);
		poolingContextSource.setContextSource(contextSourceMock);

		// Get a context
		final DirContext result = poolingContextSource.getReadOnlyContext();

		assertThat(result.getClass()).isEqualTo(MutableDelegatingLdapContext.class);
	}

	@Test
	public void testConstructorGetReadOnlyLdapContext() throws Exception {

		given(contextSourceMock.getReadOnlyContext()).willReturn(ldapContextMock);

		final MutablePooledContextSource poolingContextSource = new MutablePooledContextSource(contextSourceMock, null);

		// Get a context
		final DirContext result = poolingContextSource.getReadOnlyContext();

		assertThat(result.getClass()).isEqualTo(MutableDelegatingLdapContext.class);
	}

	@Test
	public void testRequestControlsAreNotRetainedAfterContextIsReturnedToPool() throws Exception {
		AtomicReference<Control[]> connectionControls = new AtomicReference<>();
		willAnswer((invocation) -> {
			connectionControls.set(invocation.getArgument(0));
			return null;
		}).given(this.ldapContextMock).setRequestControls(any());
		given(this.ldapContextMock.getRequestControls()).willAnswer((invocation) -> connectionControls.get());
		given(this.contextSourceMock.getReadOnlyContext()).willReturn(this.ldapContextMock);

		MutablePooledContextSource poolingContextSource = new MutablePooledContextSource(this.contextSourceMock,
				new PoolConfig());

		LdapContext first = (LdapContext) poolingContextSource.getReadOnlyContext();
		first.setRequestControls(new Control[] { new PagedResultsControl(10, Control.CRITICAL) });
		assertThat(first.getRequestControls()).hasSize(1);
		first.close();

		LdapContext second = (LdapContext) poolingContextSource.getReadOnlyContext();
		assertThat(second.getRequestControls()).isNull();
		verify(this.contextSourceMock).getReadOnlyContext();
	}

	@Test
	public void testContextIsDiscardedAfterStartTlsAttempt() throws Exception {
		LdapContext replacement = mock(LdapContext.class);
		given(this.contextSourceMock.getReadOnlyContext()).willReturn(this.ldapContextMock, replacement);
		StartTlsRequest request = new StartTlsRequest();
		given(this.ldapContextMock.extendedOperation(request)).willThrow(new NamingException("StartTLS failed"));

		MutablePooledContextSource poolingContextSource = new MutablePooledContextSource(this.contextSourceMock,
				new PoolConfig());

		LdapContext first = (LdapContext) poolingContextSource.getReadOnlyContext();
		assertThatExceptionOfType(NamingException.class).isThrownBy(() -> first.extendedOperation(request));
		first.close();
		verify(this.ldapContextMock).close();

		LdapContext second = (LdapContext) poolingContextSource.getReadOnlyContext();
		second.getRequestControls();
		verify(replacement).getRequestControls();
	}

}

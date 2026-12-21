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
import javax.naming.ldap.StartTlsResponse;

import org.junit.jupiter.api.Test;

import org.springframework.ldap.pool2.AbstractPoolTestCase;
import org.springframework.ldap.pool2.MutableDelegatingLdapContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willAnswer;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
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
	public void testUnchangedContextIsReused() throws Exception {
		given(this.contextSourceMock.getReadOnlyContext()).willReturn(this.ldapContextMock);
		MutablePooledContextSource poolingContextSource = new MutablePooledContextSource(this.contextSourceMock,
				new PoolConfig());
		try {
			LdapContext first = (LdapContext) poolingContextSource.getReadOnlyContext();
			try {
				first.getRequestControls();
			}
			finally {
				first.close();
			}
			LdapContext second = (LdapContext) poolingContextSource.getReadOnlyContext();
			try {
				second.getRequestControls();
				verify(this.contextSourceMock).getReadOnlyContext();
				verify(this.ldapContextMock, times(2)).getRequestControls();
			}
			finally {
				second.close();
			}
		}
		finally {
			poolingContextSource.destroy();
		}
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

		try {
			LdapContext first = (LdapContext) poolingContextSource.getReadOnlyContext();
			try {
				first.setRequestControls(new Control[] { new PagedResultsControl(10, Control.CRITICAL) });
				assertThat(first.getRequestControls()).hasSize(1);
			}
			finally {
				first.close();
			}

			LdapContext second = (LdapContext) poolingContextSource.getReadOnlyContext();
			try {
				assertThat(second.getRequestControls()).isNull();
				verify(this.contextSourceMock).getReadOnlyContext();
				verify(this.ldapContextMock, times(2)).getRequestControls();
			}
			finally {
				second.close();
			}
		}
		finally {
			poolingContextSource.destroy();
		}
	}

	@Test
	public void testContextIsDiscardedWhenRequestControlsCannotBeCleared() throws Exception {
		LdapContext replacement = mock(LdapContext.class);
		given(this.contextSourceMock.getReadOnlyContext()).willReturn(this.ldapContextMock, replacement);
		willThrow(new NamingException("Cannot clear request controls")).given(this.ldapContextMock)
			.setRequestControls(isNull());
		MutablePooledContextSource poolingContextSource = new MutablePooledContextSource(this.contextSourceMock,
				new PoolConfig());

		try {
			LdapContext first = (LdapContext) poolingContextSource.getReadOnlyContext();
			try {
				first.setRequestControls(new Control[] { new PagedResultsControl(10, Control.CRITICAL) });
			}
			finally {
				first.close();
			}
			verify(this.ldapContextMock).close();
			LdapContext second = (LdapContext) poolingContextSource.getReadOnlyContext();
			try {
				second.getRequestControls();
				verify(replacement).getRequestControls();
				verify(this.contextSourceMock, times(2)).getReadOnlyContext();
			}
			finally {
				second.close();
			}
		}
		finally {
			poolingContextSource.destroy();
		}
	}

	@Test
	public void testContextIsDiscardedAfterStartTlsAttempt() throws Exception {
		LdapContext replacement = mock(LdapContext.class);
		StartTlsRequest request = new StartTlsRequest();
		StartTlsResponse response = mock(StartTlsResponse.class);
		given(this.contextSourceMock.getReadOnlyContext()).willReturn(this.ldapContextMock, replacement);
		given(this.ldapContextMock.extendedOperation(request)).willReturn(response);
		MutablePooledContextSource poolingContextSource = new MutablePooledContextSource(this.contextSourceMock,
				new PoolConfig());

		try {
			LdapContext first = (LdapContext) poolingContextSource.getReadOnlyContext();
			try {
				first.extendedOperation(request);
			}
			finally {
				first.close();
			}

			verify(this.ldapContextMock).close();
			LdapContext second = (LdapContext) poolingContextSource.getReadOnlyContext();
			try {
				second.getRequestControls();
				verify(replacement).getRequestControls();
				verify(this.contextSourceMock, times(2)).getReadOnlyContext();
			}
			finally {
				second.close();
			}
		}
		finally {
			poolingContextSource.destroy();
		}
	}

}

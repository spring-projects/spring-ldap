/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.pool2;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;

import javax.naming.NamingException;
import javax.naming.ldap.Control;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

/**
 * Unit tests for the MutableDelegatingLdapContext class.
 *
 * @author Ulrik Sandberg
 */
public class MutableDelegatingLdapContextTests extends AbstractPoolTestCase {

	@Test
	public void testSupportedMethodsAllowedToCall() throws Exception {
		final MutableDelegatingLdapContext delegatingLdapContext = new MutableDelegatingLdapContext(keyedObjectPoolMock,
				ldapContextMock, DirContextType.READ_ONLY);

		delegatingLdapContext.setRequestControls(null);

		verify(ldapContextMock).setRequestControls(null);
	}

	@Test
	public void testContextIsInvalidatedWhenRequestControlsCannotBeCleared() throws Exception {
		willThrow(new NamingException("Cannot clear request controls")).given(ldapContextMock).setRequestControls(null);
		MutableDelegatingLdapContext delegatingLdapContext = new MutableDelegatingLdapContext(keyedObjectPoolMock,
				ldapContextMock, DirContextType.READ_ONLY);

		delegatingLdapContext.setRequestControls(new Control[0]);
		delegatingLdapContext.close();

		verify(keyedObjectPoolMock).invalidateObject(DirContextType.READ_ONLY, ldapContextMock);
		verify(keyedObjectPoolMock, never()).returnObject(any(), any());
	}

	/**
	 * Every non-private method declared here, other than {@code close}, lets a borrower
	 * change state on the shared pooled connection. That state must be reset in
	 * {@link MutableDelegatingLdapContext#close()} or, if it cannot be reset, the context
	 * must be discarded with {@link DelegatingContext#discardOnClose()}. Otherwise, it
	 * will leak to the next borrower. If you are adding a method, handle its state and
	 * add a test for it, then update this list.
	 */
	@Test
	public void testOnlyKnownMutatorsAreDeclared() {
		assertThat(Arrays.stream(MutableDelegatingLdapContext.class.getDeclaredMethods())
			.filter((method) -> !method.isSynthetic() && !Modifier.isPrivate(method.getModifiers()))
			.map(Method::getName)).containsExactlyInAnyOrder("setRequestControls", "close");
	}

}

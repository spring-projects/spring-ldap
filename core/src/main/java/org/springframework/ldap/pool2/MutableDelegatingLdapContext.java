/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.pool2;

import javax.naming.NamingException;
import javax.naming.ldap.Control;
import javax.naming.ldap.LdapContext;

import org.apache.commons.pool2.KeyedObjectPool;

import org.springframework.ldap.pool2.factory.MutablePooledContextSource;

/**
 * Used by {@link MutablePooledContextSource} to wrap a {@link LdapContext}, delegating
 * most methods to the underlying context. This class extends
 * {@link DelegatingLdapContext}, allowing request controls to be set on the wrapped ldap
 * context. This enables the Spring LDAP pooling to be used for scenarios such as paged
 * results.
 *
 * @author Ulrik Sandberg
 * @author Anindya Chatterjee
 * @since 2.0
 */
public class MutableDelegatingLdapContext extends DelegatingLdapContext {

	private boolean requestControlsChanged;

	/**
	 * Create a new mutable delegating ldap context for the specified pool, context and
	 * context type.
	 * @param keyedObjectPool The pool the delegate context was checked out from.
	 * @param delegateLdapContext The ldap context to delegate operations to.
	 * @param dirContextType The type of context, used as a key for the pool.
	 * @throws IllegalArgumentException if any of the arguments are null
	 */
	public MutableDelegatingLdapContext(KeyedObjectPool keyedObjectPool, LdapContext delegateLdapContext,
			DirContextType dirContextType) {
		super(keyedObjectPool, delegateLdapContext, dirContextType);
	}

	private LdapContext requireNonNullLdapContext() throws NamingException {
		assertOpen();
		return java.util.Objects.requireNonNull(getDelegateLdapContext());
	}

	public void setRequestControls(Control[] requestControls) throws NamingException {
		LdapContext ldapContext = requireNonNullLdapContext();
		this.requestControlsChanged = true;
		ldapContext.setRequestControls(requestControls);
	}

	/**
	 * {@inheritDoc}
	 *
	 * <p>
	 * Clears any request controls set through this context first. If they cannot be
	 * cleared, the pooled context is discarded instead of returned to the pool.
	 */
	@Override
	public void close() throws NamingException {
		LdapContext ldapContext = getDelegateLdapContext();
		if (ldapContext != null && this.requestControlsChanged) {
			try {
				ldapContext.setRequestControls(null);
			}
			catch (NamingException | RuntimeException ex) {
				discardOnClose();
			}
		}
		super.close();
	}

}

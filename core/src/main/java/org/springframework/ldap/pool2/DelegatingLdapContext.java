/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.pool2;

import javax.naming.NamingException;
import javax.naming.directory.DirContext;
import javax.naming.ldap.Control;
import javax.naming.ldap.ExtendedRequest;
import javax.naming.ldap.ExtendedResponse;
import javax.naming.ldap.LdapContext;
import javax.naming.ldap.StartTlsRequest;

import org.apache.commons.pool2.KeyedObjectPool;
import org.jspecify.annotations.Nullable;

import org.springframework.ldap.pool2.factory.PooledContextSource;
import org.springframework.util.Assert;

/**
 * Used by {@link PooledContextSource} to wrap a {@link LdapContext}, delegating most
 * methods to the underlying context. This class extends {@link DelegatingDirContext}
 * which handles returning the context to the pool on a call to {@link #close()}
 *
 * @author Eric Dalquist
 * @author Anindya Chatterjee
 * @since 2.0
 */
public class DelegatingLdapContext extends DelegatingDirContext implements LdapContext {

	private @Nullable LdapContext delegateLdapContext;

	/**
	 * Create a new delegating ldap context for the specified pool, context and context
	 * type.
	 * @param keyedObjectPool The pool the delegate context was checked out from.
	 * @param delegateLdapContext The ldap context to delegate operations to.
	 * @param dirContextType The type of context, used as a key for the pool.
	 * @throws IllegalArgumentException if any of the arguments are null
	 */
	public DelegatingLdapContext(KeyedObjectPool<Object, Object> keyedObjectPool, LdapContext delegateLdapContext,
			DirContextType dirContextType) {
		super(keyedObjectPool, delegateLdapContext, dirContextType);
		Assert.notNull(delegateLdapContext, "delegateLdapContext may not be null");

		this.delegateLdapContext = delegateLdapContext;
	}

	// ***** Helper Methods *****//

	/**
	 * Get the direct delegate for this ldap context proxy.
	 * @return The direct delegate for this ldap context proxy
	 */
	public @Nullable LdapContext getDelegateLdapContext() {
		return this.delegateLdapContext;
	}

	// cannot return subtype in overridden method unless Java5
	public @Nullable DirContext getDelegateDirContext() {
		return this.getDelegateLdapContext();
	}

	/**
	 * Recursively inspect delegates until a non-delegating ldap context is found.
	 * @return The innermost (real) DirContext that is being delegated to.
	 */
	public @Nullable LdapContext getInnermostDelegateLdapContext() {
		final LdapContext delegateLdapContext = this.getDelegateLdapContext();

		if (delegateLdapContext instanceof DelegatingLdapContext) {
			return ((DelegatingLdapContext) delegateLdapContext).getInnermostDelegateLdapContext();
		}

		return delegateLdapContext;
	}

	protected void assertOpen() throws NamingException {
		if (this.delegateLdapContext == null) {
			throw new NamingException("LdapContext is closed.");
		}

		super.assertOpen();
	}

	private LdapContext requireNonNullLdapContext() throws NamingException {
		assertOpen();
		return java.util.Objects.requireNonNull(getDelegateLdapContext());
	}

	// ***** Object methods *****//

	/**
	 * {@inheritDoc}
	 */
	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (!(obj instanceof LdapContext)) {
			return false;
		}

		final LdapContext thisLdapContext = this.getInnermostDelegateLdapContext();
		LdapContext otherLdapContext = (LdapContext) obj;
		if (otherLdapContext instanceof DelegatingLdapContext) {
			otherLdapContext = ((DelegatingLdapContext) otherLdapContext).getInnermostDelegateLdapContext();
		}

		return thisLdapContext == otherLdapContext
				|| (thisLdapContext != null && thisLdapContext.equals(otherLdapContext));
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public int hashCode() {
		final LdapContext context = this.getInnermostDelegateLdapContext();
		return (context != null) ? context.hashCode() : 0;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public String toString() {
		final LdapContext context = this.getInnermostDelegateLdapContext();
		return (context != null) ? context.toString() : "LdapContext is closed";
	}

	// ***** LdapContext Interface Delegates *****//

	/**
	 * {@inheritDoc}
	 *
	 * <p>
	 * Since StartTLS changes the underlying connection, any StartTLS attempt, including a
	 * failed one, causes the pooled context to be discarded on {@link #close()}.
	 */
	@Override
	public ExtendedResponse extendedOperation(ExtendedRequest request) throws NamingException {
		LdapContext ldapContext = requireNonNullLdapContext();
		if (request != null && StartTlsRequest.OID.equals(request.getID())) {
			discardOnClose();
		}
		return ldapContext.extendedOperation(request);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public Control[] getConnectControls() throws NamingException {
		return requireNonNullLdapContext().getConnectControls();
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public Control[] getRequestControls() throws NamingException {
		return requireNonNullLdapContext().getRequestControls();
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public Control[] getResponseControls() throws NamingException {
		return requireNonNullLdapContext().getResponseControls();
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public LdapContext newInstance(Control[] requestControls) throws NamingException {
		throw new UnsupportedOperationException("Cannot call newInstance on a pooled context");
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void reconnect(Control[] connCtls) throws NamingException {
		throw new UnsupportedOperationException("Cannot call reconnect on a pooled context");
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void setRequestControls(Control[] requestControls) throws NamingException {
		throw new UnsupportedOperationException("Cannot call setRequestControls on a pooled context");
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void close() throws NamingException {
		if (this.delegateLdapContext == null) {
			return;
		}

		super.close();
		this.delegateLdapContext = null;
	}

}

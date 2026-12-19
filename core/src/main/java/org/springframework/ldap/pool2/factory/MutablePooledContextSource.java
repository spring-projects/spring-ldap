/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.pool2.factory;

import javax.naming.directory.DirContext;
import javax.naming.ldap.LdapContext;

import org.jspecify.annotations.Nullable;

import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.ldap.core.ContextSource;
import org.springframework.ldap.pool2.DelegatingDirContext;
import org.springframework.ldap.pool2.DirContextType;
import org.springframework.ldap.pool2.MutableDelegatingLdapContext;

/**
 * A {@link PooledContextSource} subclass that creates
 * {@link MutableDelegatingLdapContext} instances. This enables the Spring LDAP pooling to
 * be used in scenarios that require request controls to be set, such as paged results.
 * <p>
 * Request controls set through the returned context are written through to the pooled
 * connection, so they are per-borrower state: they are cleared when the context is closed
 * and returned to the pool, and must be set again by the next borrower.
 *
 * @author Anindya Chatterjee
 * @since 2.0
 */
public class MutablePooledContextSource extends PooledContextSource {

	/**
	 * Creates a new pooling context source, setting up the DirContext object factory and
	 * generic keyed object pool.
	 * @param poolConfig pool configurations to set.
	 * @deprecated Please supply the underlying {@link ContextSource} in the constructor
	 */
	@Deprecated
	public MutablePooledContextSource(@Nullable PoolConfig poolConfig) {
		super(poolConfig);
	}

	/**
	 * Creates a new pooling context source, setting up the DirContext object factory and
	 * generic keyed object pool.
	 * @param contextSource the underlying {@link ContextSource}
	 * @param poolConfig pool configurations to set.
	 * @since 4.1
	 */
	public MutablePooledContextSource(ContextSource contextSource, @Nullable PoolConfig poolConfig) {
		super(contextSource, poolConfig);
	}

	protected DirContext getContext(DirContextType dirContextType) {
		final DirContext dirContext;
		try {
			dirContext = (DirContext) this.keyedObjectPool.borrowObject(dirContextType);
		}
		catch (Exception ex) {
			throw new DataAccessResourceFailureException("Failed to borrow DirContext from pool.", ex);
		}

		if (dirContext instanceof LdapContext) {
			return new MutableDelegatingLdapContext(this.keyedObjectPool, (LdapContext) dirContext, dirContextType);
		}

		return new DelegatingDirContext(this.keyedObjectPool, dirContext, dirContextType);
	}

}

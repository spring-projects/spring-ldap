/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.core.support;

import org.springframework.ldap.core.ContextMapper;
import org.springframework.ldap.core.DirContextOperations;

/**
 * Abstract superclass that may be used instead of implementing {@link ContextMapper}
 * directly. Subclassing from this superclass, the supplied context will be automatically
 * cast to <code>DirContextOperations</code>. Note that if you use your own
 * <code>DirObjectFactory</code>, this implementation will fail with a
 * <code>ClassCastException</code>.
 *
 * @author Mattias Hellborg Arthursson
 *
 */
public abstract class AbstractContextMapper<T> implements ContextMapper<T> {

	/**
	 * {@inheritDoc}
	 * @throws ClassCastException if a custom <code>DirObjectFactory</code> implementation
	 * is used, causing the objects passed in be anything else than
	 * {@link DirContextOperations} instances.
	 */
	@Override
	public final T mapFromContext(Object ctx) {
		return doMapFromContext((DirContextOperations) ctx);
	}

	/**
	 * Map a single <code>DirContextOperation</code> to an object. The supplied instance
	 * is the object supplied to {@link #mapFromContext(Object)} cast to a
	 * <code>DirContextOperations</code>.
	 * @param ctx the context to map to an object.
	 * @return an object built from the data in the context.
	 */
	protected abstract T doMapFromContext(DirContextOperations ctx);

}

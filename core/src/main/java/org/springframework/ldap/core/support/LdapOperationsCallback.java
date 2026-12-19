/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.core.support;

import org.springframework.ldap.core.LdapOperations;

/**
 * Callback interface to be used together with {@link SingleContextSource}.
 *
 * @author Mattias Hellborg Arthursson
 * @since 2.0
 * @see SingleContextSource#doWithSingleContext(org.springframework.ldap.core.ContextSource,
 * LdapOperationsCallback)
 * @see SingleContextSource#doWithSingleContext(org.springframework.ldap.core.ContextSource,
 * LdapOperationsCallback, boolean, boolean, boolean)
 */
public interface LdapOperationsCallback<T> {

	/**
	 * Perform a sequence of LDAP operations on the supplied LdapOperations instance. The
	 * underlying DirContext that the operations will work on is guaranteed to always be
	 * exact same instance during the lifetime of this method.
	 * @param operations the LdapOperations instance to perform operations on.
	 * @return The aggregated result of all the performed operations.
	 */
	T doWithLdapOperations(LdapOperations operations);

}

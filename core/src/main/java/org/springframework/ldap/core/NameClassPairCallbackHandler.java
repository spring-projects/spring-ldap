/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.core;

import javax.naming.NameClassPair;
import javax.naming.NamingException;

/**
 * Callback interface used by {@link LdapTemplate} search, list and listBindings methods.
 * Implementations of this interface perform the actual work of extracting results from a
 * single <code>NameClassPair</code> (a <code>NameClassPair</code>, <code>Binding</code>
 * or <code>SearchResult</code> depending on the search operation) returned by an LDAP
 * search operation, such as search(), list(), and listBindings().
 *
 * @author Mattias Hellborg Arthursson
 */
public interface NameClassPairCallbackHandler {

	/**
	 * Handle one entry. This method will be called once for each entry returned by a
	 * search or list.
	 * @param nameClassPair the NameClassPair returned from the
	 * <code>NamingEnumeration</code>.
	 * @throws NamingException if an error occurs.
	 */
	void handleNameClassPair(NameClassPair nameClassPair) throws NamingException;

}

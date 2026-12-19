/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.query;

import javax.naming.directory.SearchControls;

/**
 * Type safe definitions of search scopes.
 *
 * @author Mattias Hellborg Arthursson
 * @since 2.0
 */
public enum SearchScope {

	/**
	 * Corresponds to {@link SearchControls#OBJECT_SCOPE}.
	 */
	OBJECT(SearchControls.OBJECT_SCOPE),
	/**
	 * Corresponds to {@link SearchControls#ONELEVEL_SCOPE}.
	 */
	ONELEVEL(SearchControls.ONELEVEL_SCOPE),
	/**
	 * Corresponds to {@link SearchControls#SUBTREE_SCOPE}.
	 */
	SUBTREE(SearchControls.SUBTREE_SCOPE);

	private final int id;

	SearchScope(int id) {
		this.id = id;
	}

	public int getId() {
		return this.id;
	}

}

/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.query;

import javax.naming.Name;

import org.jspecify.annotations.Nullable;

import org.springframework.ldap.filter.Filter;

/**
 * Holds all information regarding a Ldap query to be performed. Contains information
 * regarding search base, search scope, time and count limits, and search filter.
 *
 * @author Mattias Hellborg Arthursson
 * @since 2.0
 * @see LdapQueryBuilder
 * @see org.springframework.ldap.core.LdapOperations#search(LdapQuery,
 * org.springframework.ldap.core.AttributesMapper)
 * @see org.springframework.ldap.core.LdapOperations#search(LdapQuery,
 * org.springframework.ldap.core.ContextMapper)
 * @see org.springframework.ldap.core.LdapOperations#searchForObject(LdapQuery,
 * org.springframework.ldap.core.ContextMapper)
 * @see org.springframework.ldap.core.LdapOperations#searchForContext(LdapQuery)
 */
public interface LdapQuery {

	/**
	 * Get the search base. Default is
	 * {@link org.springframework.ldap.support.LdapUtils#emptyLdapName()}.
	 * @return the search base.
	 */
	Name base();

	/**
	 * Get the search scope. Default is <code>null</code>, indicating that the
	 * LdapTemplate default should be used.
	 * @return the search scope.
	 */
	@Nullable SearchScope searchScope();

	/**
	 * Get the time limit. Default is <code>null</code>, indicating that the LdapTemplate
	 * default should be used.
	 * @return the time limit.
	 */
	@Nullable Integer timeLimit();

	/**
	 * Get the count limit. Default is <code>null</code>, indicating that the LdapTemplate
	 * default should be used.
	 * @return the count limit.
	 */
	@Nullable Integer countLimit();

	/**
	 * Get the attributes to return. Default is <code>null</code>, indicating that all
	 * attributes should be returned.
	 * @return the attributes to return.
	 */
	String @Nullable [] attributes();

	/**
	 * Get the filter.
	 * @return the filter.
	 */
	Filter filter();

}

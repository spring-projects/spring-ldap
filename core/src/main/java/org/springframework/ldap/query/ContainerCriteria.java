/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.query;

/**
 * And/or filter builder support for LdapQuery.
 *
 * @author Mattias Hellborg Arthursson
 * @since 2.0
 */
public interface ContainerCriteria extends LdapQuery {

	/**
	 * Append a logical And condition to the currently built filter.
	 * @param attribute Name of the attribute to specify a condition for. Values are
	 * escaped, but the attribute name is only validated as an RFC 4512 attribute
	 * description, so it should not come from untrusted input.
	 * @return A ConditionCriteria instance for specifying the compare operation.
	 * @throws IllegalStateException if {@link #or(String)} has previously been called on
	 * this instance.
	 * @throws IllegalArgumentException when the condition is specified, if the attribute
	 * is not a valid attribute description.
	 */
	ConditionCriteria and(String attribute);

	/**
	 * Append a logical Or condition to the currently built filter.
	 * @param attribute Name of the attribute to specify a condition for. Values are
	 * escaped, but the attribute name is only validated as an RFC 4512 attribute
	 * description, so it should not come from untrusted input.
	 * @return A ConditionCriteria instance for specifying the compare operation.
	 * @throws IllegalStateException if {@link #and(String)} has previously been called on
	 * this instance.
	 * @throws IllegalArgumentException when the condition is specified, if the attribute
	 * is not a valid attribute description.
	 */
	ConditionCriteria or(String attribute);

	/**
	 * Append an And condition for a nested criterion. Use
	 * {@link org.springframework.ldap.query.LdapQueryBuilder#query()} to start the nested
	 * condition. Any base query information on the nested builder instance will not be
	 * considered.
	 * @param nested the nested criterion.
	 * @return A ConditionCriteria instance for specifying the compare operation.
	 */
	ContainerCriteria and(ContainerCriteria nested);

	/**
	 * Append an Or condition for a nested criterion. Use
	 * {@link org.springframework.ldap.query.LdapQueryBuilder#query()} to start the nested
	 * condition. Any base query information on the nested builder instance will not be
	 * considered.
	 * @param nested the nested criterion.
	 * @return A ConditionCriteria instance for specifying the compare operation.
	 */
	ContainerCriteria or(ContainerCriteria nested);

}

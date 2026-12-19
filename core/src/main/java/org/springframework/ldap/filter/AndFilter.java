/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.filter;

/**
 * A filter for a logical AND. Example:
 *
 * <pre>
 *	 AndFilter filter = new AndFilter();
 *	 filter.and(new EqualsFilter(&quot;objectclass&quot;, &quot;person&quot;);
 *	 filter.and(new EqualsFilter(&quot;cn&quot;, &quot;Some CN&quot;);
 *	 System.out.println(filter.encode());
 * </pre>
 *
 * would result in: <code>(&amp;(objectclass=person)(cn=Some CN))</code>
 *
 * @author Adam Skogman
 * @author Mattias Hellborg Arthursson
 * @see org.springframework.ldap.filter.EqualsFilter
 */
public class AndFilter extends BinaryLogicalFilter {

	private static final String AMPERSAND = "&";

	/*
	 * @see org.springframework.ldap.filter.BinaryLogicalFilter#getLogicalOperator()
	 */
	protected String getLogicalOperator() {
		return AMPERSAND;
	}

	/**
	 * Add a query to the AND expression.
	 * @param query The expression to AND with the rest of the AND:ed expressions.
	 * @return This LdapAndQuery
	 */
	public AndFilter and(Filter query) {
		append(query);
		return this;
	}

}

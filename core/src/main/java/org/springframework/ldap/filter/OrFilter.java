/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.filter;

/**
 * Filter for logical OR.
 *
 * <pre>
 * OrFilter filter = new OrFilter();
 * filter.or(new EqualsFilter(&quot;objectclass&quot;, &quot;person&quot;);
 * filter.or(new EqualsFilter(&quot;objectclass&quot;, &quot;organizationalUnit&quot;);
 * System.out.println(filter.encode());
 * </pre>
 *
 * would result in: <code>(|(objectclass=person)(objectclass=organizationalUnit))</code>
 *
 * @author Adam Skogman
 * @author Mattias Hellborg Arthursson
 */
public class OrFilter extends BinaryLogicalFilter {

	private static final String PIPE_SIGN = "|";

	/**
	 * Add a query to the OR expression.
	 * @param query The query to or with the rest of the or:ed queries.
	 * @return This LdapOrQuery
	 */
	public OrFilter or(Filter query) {
		append(query);
		return this;
	}

	protected String getLogicalOperator() {
		return PIPE_SIGN;
	}

}

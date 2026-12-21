/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.filter;

import org.springframework.ldap.support.LdapEncoder;

/**
 * A filter to compare &gt;=. LDAP RFC does not allow &gt; comparison. The following code:
 *
 * <pre>
 * GreaterThanOrEqualsFilter filter = new GreaterThanOrEqualsFilter(&quot;cn&quot;, &quot;Some CN&quot;);
 * System.out.println(filter.encode());
 * </pre>
 *
 * would result in:
 *
 * <pre>
 * (cn&gt;=Some CN)
 * </pre>
 *
 * @author Mattias Hellborg Arthursson
 */
public class GreaterThanOrEqualsFilter extends CompareFilter {

	private static final String GREATER_THAN_OR_EQUALS = ">=";

	/**
	 * Convenience constructor for {@code String} value.
	 * @param attribute The name of attribute in filter.
	 * @param value The value of the attribute in the filter.
	 */
	public GreaterThanOrEqualsFilter(String attribute, String value) {
		super(attribute, GREATER_THAN_OR_EQUALS, value, LdapEncoder.filterEncode(value));
	}

	/**
	 * Convenience constructor for {@code int} value.
	 * @param attribute The name of attribute in filter.
	 * @param value The value of the attribute in the filter.
	 */
	public GreaterThanOrEqualsFilter(String attribute, int value) {
		this(attribute, String.valueOf(value));
	}

}

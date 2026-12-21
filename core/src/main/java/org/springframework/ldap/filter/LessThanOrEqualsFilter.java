/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.filter;

import org.springframework.ldap.support.LdapEncoder;

/**
 * A filter to compare &lt;=. LDAP RFC does not allow &lt; comparison. The following code:
 *
 * <pre>
 * LessThanOrEqualsFilter filter = new LessThanOrEqualsFilter(&quot;cn&quot;, &quot;Some CN&quot;);
 * System.out.println(filter.encode());
 * </pre>
 *
 * would result in:
 *
 * <pre>
 * (cn&lt;=Some CN)
 * </pre>
 *
 * @author Mattias Hellborg Arthursson
 */
public class LessThanOrEqualsFilter extends CompareFilter {

	private static final String LESS_THAN_OR_EQUALS = "<=";

	/**
	 * Convenience constructor for {@code String} value.
	 * @param attribute The name of attribute in filter.
	 * @param value The value of the attribute in the filter.
	 */
	public LessThanOrEqualsFilter(String attribute, String value) {
		super(attribute, LESS_THAN_OR_EQUALS, value, LdapEncoder.filterEncode(value));
	}

	/**
	 * Convenience constructor for {@code int} value.
	 * @param attribute The name of attribute in filter.
	 * @param value The value of the attribute in the filter.
	 */
	public LessThanOrEqualsFilter(String attribute, int value) {
		this(attribute, String.valueOf(value));
	}

}

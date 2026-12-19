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
 * System.out.println(filter.ecode());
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

	public LessThanOrEqualsFilter(String attribute, String value) {
		super(attribute, LESS_THAN_OR_EQUALS, value, LdapEncoder.filterEncode(value));
	}

	public LessThanOrEqualsFilter(String attribute, int value) {
		this(attribute, String.valueOf(value));
	}

	/**
	 * {@inheritDoc}
	 * @deprecated please extend {@link CompareFilter} instead
	 * @see org.springframework.ldap.filter.CompareFilter#getCompareString()
	 */
	@Override
	@Deprecated(forRemoval = true, since = "3.3")
	protected String getCompareString() {
		return LESS_THAN_OR_EQUALS;
	}

}

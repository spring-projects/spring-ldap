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
 * System.out.println(filter.ecode());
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

	public GreaterThanOrEqualsFilter(String attribute, String value) {
		super(attribute, GREATER_THAN_OR_EQUALS, value, LdapEncoder.filterEncode(value));
	}

	public GreaterThanOrEqualsFilter(String attribute, int value) {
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
		return GREATER_THAN_OR_EQUALS;
	}

}

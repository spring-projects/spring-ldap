/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.filter;

/**
 * A filter for 'equals'. The following code:
 *
 * <pre>
 * EqualsFilter filter = new EqualsFilter(&quot;cn&quot;, &quot;Some CN&quot;);
 * System.out.println(filter.encode());
 * </pre>
 *
 * would result in:
 *
 * <pre>
 * (cn=Some CN)
 * </pre>
 *
 * @author Adam Skogman
 */
public class EqualsFilter extends CompareFilter {

	private static final String EQUALS_SIGN = "=";

	public EqualsFilter(String attribute, String value) {
		super(attribute, value);
	}

	EqualsFilter(String attribute, String value, String encodedValue) {
		super(attribute, EQUALS_SIGN, value, encodedValue);
	}

	/**
	 * Convenience constructor for int values.
	 * @param attribute Name of attribute in filter.
	 * @param value The value of the attribute in the filter.
	 */
	public EqualsFilter(String attribute, int value) {
		super(attribute, value);
	}

	/**
	 * {@inheritDoc}
	 * @deprecated please extend {@link CompareFilter} instead
	 * @see org.springframework.ldap.filter.CompareFilter#getCompareString()
	 */
	@Override
	@Deprecated(forRemoval = true, since = "3.3")
	protected String getCompareString() {
		return EQUALS_SIGN;
	}

}

/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.filter;

import org.springframework.util.Assert;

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

	/**
	 * Constructor for binary values, such as {@code objectGUID} or {@code objectSid}.
	 * Each byte of the value is escaped as {@code \xx}, so the filter matches the exact
	 * octets supplied.
	 * @param attribute Name of attribute in filter.
	 * @param value The binary value of the attribute in the filter.
	 * @throws IllegalArgumentException if the value is null
	 * @since 4.3
	 */
	public EqualsFilter(String attribute, byte[] value) {
		this(attribute, filterEncode(value), filterEncode(value));
	}

	EqualsFilter(String attribute, String value, String encodedValue) {
		super(attribute, EQUALS_SIGN, value, encodedValue);
	}

	private static String filterEncode(byte[] value) {
		Assert.notNull(value, "value cannot be null");
		StringBuilder encodedValue = new StringBuilder(value.length * 3);
		for (byte b : value) {
			encodedValue.append('\\');
			encodedValue.append(Character.forDigit((b >> 4) & 0xf, 16));
			encodedValue.append(Character.forDigit(b & 0xf, 16));
		}
		return encodedValue.toString();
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

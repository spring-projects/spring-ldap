/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.filter;

import org.springframework.ldap.support.LdapEncoder;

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
public final class EqualsFilter extends CompareFilter {

	private static final String EQUALS_SIGN = "=";

	EqualsFilter(String attribute, String value, String encodedValue) {
		super(attribute, EQUALS_SIGN, value, encodedValue);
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
		this(attribute, LdapEncoder.filterEncode(value), LdapEncoder.filterEncode(value));
	}

	/**
	 * Convenience constructor for {@code String} value.
	 * @param attribute The name of attribute in filter.
	 * @param value The value of the attribute in the filter.
	 */
	public EqualsFilter(String attribute, String value) {
		this(attribute, value, LdapEncoder.filterEncode(value));
	}

	/**
	 * Convenience constructor for {@code int} value.
	 * @param attribute The name of attribute in filter.
	 * @param value The value of the attribute in the filter.
	 */
	public EqualsFilter(String attribute, int value) {
		this(attribute, String.valueOf(value));
	}

}

/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.filter;

import org.springframework.ldap.support.LdapEncoder;

/**
 * This filter allows the user to specify wildcards (*) by not escaping them in the
 * filter. The following code:
 *
 * <pre>
 * LikeFilter filter = new LikeFilter(&quot;cn&quot;, &quot;foo*&quot;);
 * System.out.println(filter.ecode());
 * </pre>
 *
 * would result in:
 *
 * <pre>
 *  (cn=foo*)
 * </pre>
 *
 * @author Anders Henja
 * @author Mattias Hellborg Arthursson
 */
public class LikeFilter extends EqualsFilter {

	public LikeFilter(String attribute, String value) {
		super(attribute, value, encodeValueInternal(value));
	}

	private static String encodeValueInternal(String value) {
		// just return if blank string
		if (value == null) {
			return "";
		}

		String[] substrings = value.split("\\*", -2);

		if (substrings.length == 1) {
			return LdapEncoder.filterEncode(substrings[0]);
		}

		StringBuilder buff = new StringBuilder();
		for (int i = 0; i < substrings.length; i++) {
			buff.append(LdapEncoder.filterEncode(substrings[i]));
			if (i < substrings.length - 1) {
				buff.append("*");
			}
		}

		return buff.toString();
	}

	/**
	 * {@inheritDoc}
	 * @deprecated please extend {@link CompareFilter} instead
	 */
	@Override
	@Deprecated(forRemoval = true, since = "3.3")
	protected String encodeValue(String value) {
		return encodeValueInternal(value);
	}

}

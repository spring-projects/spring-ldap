/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.filter;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.jspecify.annotations.Nullable;

import org.springframework.ldap.support.LdapEncoder;
import org.springframework.util.StringUtils;

/**
 * This filter automatically converts all whitespace to wildcards (*). The following code:
 *
 * <pre>
 * WhitespaceWildcardsFilter filter = new WhitespaceWildcardsFilter(&quot;cn&quot;, &quot;Some CN&quot;);
 * System.out.println(filter.encode());
 * </pre>
 *
 * would result in: <code>(cn=*Some*CN*)</code>
 *
 * @author Adam Skogman
 * @author Mattias Hellborg Arthursson
 * @author Ngoc Nhan
 */
public final class WhitespaceWildcardsFilter extends CompareFilter {

	private static final Pattern STAR_REPLACE_PATTERN = Pattern.compile("\\s+");

	private static final String EQUALS_SIGN = "=";

	/**
	 * Convenience constructor for {@code String} value.
	 * @param attribute The name of attribute in filter.
	 * @param value The value of the attribute in the filter.
	 */
	public WhitespaceWildcardsFilter(String attribute, @Nullable String value) {
		super(attribute, EQUALS_SIGN, value, encodeValueInternal(value));
	}

	private static String encodeValueInternal(@Nullable String value) {

		// blank string means just ONE star
		if (!StringUtils.hasText(value)) {
			return "*";
		}

		// filter encode so that any stars etc. are preserved
		String filterEncoded = LdapEncoder.filterEncode(value.trim());

		// Now replace all whitespace with stars
		Matcher m = STAR_REPLACE_PATTERN.matcher(filterEncoded);

		// possibly 2 longer (stars at ends)
		StringBuffer buff = new StringBuffer(value.length() + 2);

		buff.append('*');

		while (m.find()) {
			m.appendReplacement(buff, "*");
		}
		m.appendTail(buff);

		buff.append('*');

		return buff.toString();
	}

}

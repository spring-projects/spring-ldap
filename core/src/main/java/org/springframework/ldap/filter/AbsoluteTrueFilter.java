/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.filter;

/**
 * A filter that will always evaluate to <code>true</code>, as specified in RFC4526.
 *
 * @author Mattias Hellborg Arthursson
 * @since 1.3.2
 * @see <a href="https://tools.ietf.org/html/rfc4526">RFC4526</a>
 */
public class AbsoluteTrueFilter extends AbstractFilter {

	public StringBuffer encode(StringBuffer buff) {
		buff.append("(&)");
		return buff;
	}

}

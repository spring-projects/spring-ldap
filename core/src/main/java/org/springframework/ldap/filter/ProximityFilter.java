/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.filter;

import org.springframework.ldap.support.LdapEncoder;

/**
 * A filter for 'proximity'. The following code:
 *
 * <pre>
 * ProximityFilter filter = new ProximityFilter(&quot;cn&quot;, &quot;Some CN&quot;);
 * System.out.println(filter.encode());
 * </pre>
 *
 * would result in:
 *
 * <pre>
 * (cn~=Some CN)
 * </pre>
 *
 * @author Moritz Kobel
 * @since 3.3
 */
public final class ProximityFilter extends CompareFilter {

	private static final String PROXIMITY_SIGN = "~=";

	public ProximityFilter(String attribute, String value) {
		super(attribute, PROXIMITY_SIGN, value, LdapEncoder.filterEncode(value));
	}

}

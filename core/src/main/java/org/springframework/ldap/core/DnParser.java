/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.core;

/**
 * A parser for RFC2253-compliant Distinguished Names.
 *
 * @author Mattias Hellborg Arthursson
 * @deprecated {@link DistinguishedName} and associated classes are deprecated as of 2.0.
 */
@Deprecated
public interface DnParser {

	/**
	 * Parse a full Distinguished Name.
	 * @return the <code>DistinguishedName</code> corresponding to the parsed stream.
	 */
	DistinguishedName dn() throws ParseException;

	/**
	 * Parse a Relative Distinguished Name.
	 * @return the next rdn on the stream.
	 */
	LdapRdn rdn() throws ParseException;

}

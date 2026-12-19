/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap;

/**
 * Thrown to indicate that an invalid value has been supplied to an LDAP operation. This
 * could be an invalid filter or dn.
 *
 * @author Mattias Hellborg Arthursson
 */
public class BadLdapGrammarException extends NamingException {

	private static final long serialVersionUID = 961612585331409470L;

	public BadLdapGrammarException(String message) {
		super(message);
	}

	public BadLdapGrammarException(String message, Throwable cause) {
		super(message, cause);
	}

}

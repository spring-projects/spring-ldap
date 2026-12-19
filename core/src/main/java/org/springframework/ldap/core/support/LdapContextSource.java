/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.core.support;

import java.util.Hashtable;

import javax.naming.NamingException;
import javax.naming.directory.DirContext;
import javax.naming.ldap.InitialLdapContext;

/**
 * ContextSource implementation which creates an <code>InitialLdapContext</code> instance.
 * For configuration information, see
 * {@link org.springframework.ldap.core.support.AbstractContextSource
 * AbstractContextSource}.
 *
 * @author Mattias Hellborg Arthursson
 * @author Adam Skogman
 * @author Ulrik Sandberg
 * @see org.springframework.ldap.core.support.AbstractContextSource
 */
public class LdapContextSource extends AbstractContextSource {

	/*
	 * @see
	 * org.springframework.ldap.support.AbstractContextSource#getDirContextInstance(java.
	 * util.Hashtable)
	 */
	protected DirContext getDirContextInstance(Hashtable<String, Object> environment) throws NamingException {
		return new InitialLdapContext(environment, null);
	}

}

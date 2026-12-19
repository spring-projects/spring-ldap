/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.core.support;

import java.util.Hashtable;

import javax.naming.NamingException;
import javax.naming.directory.DirContext;
import javax.naming.directory.InitialDirContext;

/**
 * ContextSource implementation which creates InitialDirContext instances, for LDAPv2
 * compatibility. For configuration information, see
 * {@link org.springframework.ldap.core.support.AbstractContextSource
 * AbstractContextSource}.
 *
 * @author Mattias Hellborg Arthursson
 * @see org.springframework.ldap.core.support.AbstractContextSource
 */
public class DirContextSource extends AbstractContextSource {

	/**
	 * Create a new InitialDirContext instance.
	 * @param environment the environment to use when creating the context.
	 * @return a new InitialDirContext implementation.
	 */
	protected DirContext getDirContextInstance(Hashtable environment) throws NamingException {
		return new InitialDirContext(environment);
	}

}

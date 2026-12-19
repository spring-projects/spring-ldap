/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.core.support;

import java.util.Hashtable;

import javax.naming.NamingException;
import javax.naming.directory.DirContext;

import org.springframework.ldap.support.LdapUtils;

/**
 * An adapter that maps {@link NamingException}s to
 * {@link org.springframework.ldap.NamingException}s.
 */
class DirContextAuthenticationStrategyAdapter implements DirContextAuthenticationStrategy {

	DirContextAuthenticationStrategy delegate = new SimpleDirContextAuthenticationStrategy();

	@Override
	public void setupEnvironment(Hashtable<String, Object> env, String principals, String credentials) {
		try {
			this.delegate.setupEnvironment(env, principals, credentials);
		}
		catch (NamingException ex) {
			throw LdapUtils.convertLdapException(ex);
		}
	}

	@Override
	public DirContext processContextAfterCreation(DirContext ctx, String principals, String credentials) {
		try {
			return this.delegate.processContextAfterCreation(ctx, principals, credentials);
		}
		catch (NamingException ex) {
			LdapUtils.closeContext(ctx);
			throw LdapUtils.convertLdapException(ex);
		}
	}

}

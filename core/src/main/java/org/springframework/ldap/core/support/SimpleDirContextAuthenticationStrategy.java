/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.core.support;

import java.util.Hashtable;

import javax.naming.Context;
import javax.naming.directory.DirContext;

import org.springframework.ldap.AuthenticationException;
import org.springframework.util.StringUtils;

/**
 * The default {@link DirContextAuthenticationStrategy} implementation, setting the
 * <code>DirContext</code> environment up for 'SIMPLE' authentication, and specifying the
 * user DN and password as SECURITY_PRINCIPAL and SECURITY_CREDENTIALS respectively in the
 * authenticated environment before the context is created.
 *
 * @author Mattias Hellborg Arthursson
 */
public class SimpleDirContextAuthenticationStrategy implements DirContextAuthenticationStrategy {

	private static final String SIMPLE_AUTHENTICATION = "simple";

	/*
	 * (non-Javadoc)
	 *
	 * @see org.springframework.ldap.core.support.DirContextAuthenticationStrategy#
	 * setupEnvironment(java.util.Hashtable, java.lang.String, java.lang.String)
	 */
	public void setupEnvironment(Hashtable<String, Object> env, String userDn, String password) {
		if (StringUtils.hasLength(userDn) && !StringUtils.hasLength(password)) {
			throw new AuthenticationException(
					new javax.naming.AuthenticationException("password must be provided when userDn is set"));
		}
		env.put(Context.SECURITY_AUTHENTICATION, SIMPLE_AUTHENTICATION);
		env.put(Context.SECURITY_PRINCIPAL, userDn);
		env.put(Context.SECURITY_CREDENTIALS, password);
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see org.springframework.ldap.core.support.DirContextAuthenticationStrategy#
	 * processContextAfterCreation(javax.naming.directory.DirContext, java.lang.String,
	 * java.lang.String)
	 */
	public DirContext processContextAfterCreation(DirContext ctx, String userDn, String password) {
		return ctx;
	}

}

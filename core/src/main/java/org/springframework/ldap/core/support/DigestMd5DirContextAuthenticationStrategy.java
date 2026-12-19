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
 * Authentication strategy for LDAP DIGEST-MD5 SASL mechanism.
 *
 * @author Marvin S. Addison
 * @since 1.3.1
 * @deprecated as of 4.3.0, because
 * <a href="https://www.rfc-editor.org/rfc/rfc6331.html">RFC 6331</a> moved DIGEST-MD5 to
 * historic. Use simple bind over TLS instead, with
 * {@link DefaultTlsDirContextAuthenticationStrategy} or an {@code ldaps://} URL.
 */
@Deprecated(since = "4.3.0")
public class DigestMd5DirContextAuthenticationStrategy implements DirContextAuthenticationStrategy {

	/** Authentication type for DIGEST-MD5 auth. */
	private static final String DIGEST_MD5_AUTHENTICATION = "DIGEST-MD5";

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
		env.put(Context.SECURITY_AUTHENTICATION, DIGEST_MD5_AUTHENTICATION);
		// userDn should be a bare username for DIGEST-MD5
		env.put(Context.SECURITY_PRINCIPAL, userDn);
		env.put(Context.SECURITY_CREDENTIALS, password);
	}

}

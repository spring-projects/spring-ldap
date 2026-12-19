/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap;

/**
 * Runtime exception mirroring the JNDI AuthenticationNotSupportedException.
 *
 * @author Ulrik Sandberg
 * @since 1.2
 * @see javax.naming.AuthenticationNotSupportedException
 */
public class AuthenticationNotSupportedException extends NamingSecurityException {

	public AuthenticationNotSupportedException(javax.naming.AuthenticationNotSupportedException cause) {
		super(cause);
	}

}

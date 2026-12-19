/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap;

import org.jspecify.annotations.Nullable;

/**
 * Runtime exception mirroring the JNDI AuthenticationException.
 *
 * @author Ulrik Sandberg
 * @since 1.2
 * @see javax.naming.AuthenticationException
 */
public class AuthenticationException extends NamingSecurityException {

	public AuthenticationException(javax.naming.@Nullable AuthenticationException cause) {
		super(cause);
	}

	public AuthenticationException() {
		this(null);
	}

}

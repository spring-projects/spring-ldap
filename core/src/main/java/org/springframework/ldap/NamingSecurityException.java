/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap;

import org.jspecify.annotations.Nullable;

/**
 * Runtime exception mirroring the JNDI NamingSecurityException.
 *
 * @author Ulrik Sandberg
 * @since 1.2
 * @see javax.naming.NamingSecurityException
 */
public class NamingSecurityException extends NamingException {

	public NamingSecurityException(javax.naming.@Nullable NamingSecurityException cause) {
		super(cause);
	}

}

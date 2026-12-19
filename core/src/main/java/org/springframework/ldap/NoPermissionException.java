/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap;

/**
 * Runtime exception mirroring the JNDI NoPermissionException.
 *
 * @author Ulrik Sandberg
 * @since 1.2
 * @see javax.naming.NoPermissionException
 */
public class NoPermissionException extends NamingSecurityException {

	public NoPermissionException(javax.naming.NoPermissionException cause) {
		super(cause);
	}

}

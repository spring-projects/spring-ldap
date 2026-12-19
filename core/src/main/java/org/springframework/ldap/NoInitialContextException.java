/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap;

/**
 * Runtime exception mirroring the JNDI NoInitialContextException.
 *
 * @author Ulrik Sandberg
 * @since 1.2
 * @see javax.naming.NoInitialContextException
 */
public class NoInitialContextException extends NamingException {

	public NoInitialContextException(javax.naming.NoInitialContextException cause) {
		super(cause);
	}

}

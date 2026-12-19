/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap;

/**
 * Runtime exception mirroring the JNDI NameAlreadyBoundException.
 *
 * @author Ulrik Sandberg
 * @since 1.2
 * @see javax.naming.NameAlreadyBoundException
 */
public class NameAlreadyBoundException extends NamingException {

	public NameAlreadyBoundException(javax.naming.NameAlreadyBoundException cause) {
		super(cause);
	}

}

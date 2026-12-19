/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap;

/**
 * Runtime exception mirroring the JNDI InvalidNameException.
 *
 * @author Ulrik Sandberg
 * @since 1.2
 * @see javax.naming.InvalidNameException
 */
public class InvalidNameException extends NamingException {

	public InvalidNameException(javax.naming.InvalidNameException cause) {
		super(cause);
	}

}

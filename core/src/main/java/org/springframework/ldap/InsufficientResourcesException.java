/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap;

/**
 * Runtime exception mirroring the JNDI InsufficientResourcesException.
 *
 * @author Ulrik Sandberg
 * @since 1.2
 * @see javax.naming.InsufficientResourcesException
 */
public class InsufficientResourcesException extends NamingException {

	public InsufficientResourcesException(javax.naming.InsufficientResourcesException cause) {
		super(cause);
	}

}

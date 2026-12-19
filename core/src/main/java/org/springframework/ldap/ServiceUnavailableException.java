/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap;

/**
 * Runtime exception mirroring the JNDI ServiceUnavailableException.
 *
 * @author Ulrik Sandberg
 * @since 1.2
 * @see javax.naming.ServiceUnavailableException
 */
public class ServiceUnavailableException extends NamingException {

	public ServiceUnavailableException(javax.naming.ServiceUnavailableException cause) {
		super(cause);
	}

}

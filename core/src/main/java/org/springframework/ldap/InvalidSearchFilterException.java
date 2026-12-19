/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap;

/**
 * Runtime exception mirroring the JNDI InvalidSearchFilterException.
 *
 * @author Ulrik Sandberg
 * @since 1.2
 * @see javax.naming.directory.InvalidSearchFilterException
 */
public class InvalidSearchFilterException extends NamingException {

	public InvalidSearchFilterException(javax.naming.directory.InvalidSearchFilterException cause) {
		super(cause);
	}

}

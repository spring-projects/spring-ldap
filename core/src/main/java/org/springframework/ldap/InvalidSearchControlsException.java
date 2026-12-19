/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap;

/**
 * Runtime exception mirroring the JNDI InvalidSearchControlsException.
 *
 * @author Ulrik Sandberg
 * @since 1.2
 * @see javax.naming.directory.InvalidSearchControlsException
 */
public class InvalidSearchControlsException extends NamingException {

	public InvalidSearchControlsException(javax.naming.directory.InvalidSearchControlsException cause) {
		super(cause);
	}

}

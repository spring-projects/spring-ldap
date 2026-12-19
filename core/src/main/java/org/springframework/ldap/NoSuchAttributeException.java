/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap;

/**
 * Runtime exception mirroring the JNDI NoSuchAttributeException.
 *
 * @author Ulrik Sandberg
 * @since 1.2
 * @see javax.naming.directory.NoSuchAttributeException
 */
public class NoSuchAttributeException extends NamingException {

	public NoSuchAttributeException(String message) {
		super(message);
	}

	public NoSuchAttributeException(javax.naming.directory.NoSuchAttributeException cause) {
		super(cause);
	}

}

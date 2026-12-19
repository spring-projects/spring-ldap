/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap;

/**
 * Runtime exception mirroring the JNDI InvalidAttributesException.
 *
 * @author Ulrik Sandberg
 * @since 1.2
 * @see javax.naming.directory.InvalidAttributesException
 */
public class InvalidAttributesException extends NamingException {

	public InvalidAttributesException(javax.naming.directory.InvalidAttributesException cause) {
		super(cause);
	}

}

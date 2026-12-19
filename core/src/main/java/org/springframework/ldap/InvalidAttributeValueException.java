/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap;

/**
 * Runtime exception mirroring the JNDI InvalidAttributeValueException.
 *
 * @author Ulrik Sandberg
 * @since 1.2
 * @see javax.naming.directory.InvalidAttributeValueException
 */
public class InvalidAttributeValueException extends NamingException {

	public InvalidAttributeValueException(javax.naming.directory.InvalidAttributeValueException cause) {
		super(cause);
	}

}

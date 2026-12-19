/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap;

/**
 * Runtime exception mirroring the JNDI AttributeInUseException.
 *
 * @author Ulrik Sandberg
 * @since 1.2
 * @see javax.naming.directory.AttributeInUseException
 */
public class AttributeInUseException extends NamingException {

	public AttributeInUseException(javax.naming.directory.AttributeInUseException cause) {
		super(cause);
	}

}

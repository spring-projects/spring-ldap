/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap;

/**
 * Runtime exception mirroring the JNDI AttributeModificationException.
 *
 * @author Ulrik Sandberg
 * @since 1.2
 * @see javax.naming.directory.AttributeModificationException
 */
public class AttributeModificationException extends NamingException {

	public AttributeModificationException(javax.naming.directory.AttributeModificationException cause) {
		super(cause);
	}

}

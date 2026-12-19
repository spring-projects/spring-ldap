/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap;

/**
 * Runtime exception mirroring the JNDI LinkException.
 *
 * @author Ulrik Sandberg
 * @since 1.2
 * @see javax.naming.LinkException
 */
public class LinkException extends NamingException {

	public LinkException(javax.naming.LinkException cause) {
		super(cause);
	}

}

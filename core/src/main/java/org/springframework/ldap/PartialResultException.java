/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap;

/**
 * Runtime exception mirroring the JNDI PartialResultException.
 *
 * @author Ulrik Sandberg
 * @since 1.2
 * @see javax.naming.PartialResultException
 */
public class PartialResultException extends NamingException {

	public PartialResultException(javax.naming.PartialResultException cause) {
		super(cause);
	}

}

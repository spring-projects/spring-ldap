/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap;

/**
 * Runtime exception mirroring the JNDI InterruptedNamingException.
 *
 * @author Ulrik Sandberg
 * @since 1.2
 * @see javax.naming.InterruptedNamingException
 */
public class InterruptedNamingException extends NamingException {

	public InterruptedNamingException(javax.naming.InterruptedNamingException cause) {
		super(cause);
	}

}

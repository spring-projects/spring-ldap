/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap;

/**
 * Runtime exception mirroring the JNDI CommunicationException.
 *
 * @author Ulrik Sandberg
 * @since 1.2
 * @see javax.naming.CommunicationException
 */
public class CommunicationException extends NamingException {

	public CommunicationException(javax.naming.CommunicationException cause) {
		super(cause);
	}

}

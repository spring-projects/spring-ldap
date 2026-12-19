/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap;

/**
 * Runtime exception mirroring the JNDI MalformedLinkException.
 *
 * @author Ulrik Sandberg
 * @since 1.2
 * @see javax.naming.MalformedLinkException
 */
public class MalformedLinkException extends LinkException {

	public MalformedLinkException(javax.naming.MalformedLinkException cause) {
		super(cause);
	}

}

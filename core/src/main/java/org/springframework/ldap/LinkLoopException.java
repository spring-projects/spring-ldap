/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap;

/**
 * Runtime exception mirroring the JNDI LinkLoopException.
 *
 * @author Ulrik Sandberg
 * @since 1.2
 * @see javax.naming.LinkLoopException
 */
public class LinkLoopException extends LinkException {

	public LinkLoopException(javax.naming.LinkLoopException cause) {
		super(cause);
	}

}

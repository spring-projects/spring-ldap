/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap;

/**
 * Runtime exception mirroring the JNDI LimitExceededException.
 *
 * @author Ulrik Sandberg
 * @since 1.2
 * @see javax.naming.LimitExceededException
 */
public class LimitExceededException extends NamingException {

	public LimitExceededException(javax.naming.LimitExceededException cause) {
		super(cause);
	}

}

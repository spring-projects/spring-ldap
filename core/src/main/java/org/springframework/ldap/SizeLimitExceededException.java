/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap;

/**
 * Runtime exception mirroring the JNDI SizeLimitExceededException.
 *
 * @author Ulrik Sandberg
 * @since 1.2
 * @see javax.naming.SizeLimitExceededException
 */
public class SizeLimitExceededException extends LimitExceededException {

	public SizeLimitExceededException(javax.naming.SizeLimitExceededException cause) {
		super(cause);
	}

}

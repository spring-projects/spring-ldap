/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap;

/**
 * Runtime exception mirroring the JNDI TimeLimitExceededException.
 *
 * @author Ulrik Sandberg
 * @since 1.2
 * @see javax.naming.TimeLimitExceededException
 */
public class TimeLimitExceededException extends LimitExceededException {

	public TimeLimitExceededException(javax.naming.TimeLimitExceededException cause) {
		super(cause);
	}

}

/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap;

/**
 * Runtime exception mirroring the JNDI ReferralException.
 *
 * @author Ulrik Sandberg
 * @since 1.2
 * @see javax.naming.ReferralException
 */
public class ReferralException extends NamingException {

	public ReferralException(javax.naming.ReferralException cause) {
		super(cause);
	}

}

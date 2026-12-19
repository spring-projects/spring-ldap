/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap;

/**
 * Runtime exception mirroring the JNDI ConfigurationException.
 *
 * @author Ulrik Sandberg
 * @since 1.2
 * @see javax.naming.ConfigurationException
 */
public class ConfigurationException extends NamingException {

	public ConfigurationException(javax.naming.ConfigurationException cause) {
		super(cause);
	}

}

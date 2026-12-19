/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap;

/**
 * Runtime exception mirroring the JNDI SchemaViolationException.
 *
 * @author Ulrik Sandberg
 * @since 1.2
 * @see javax.naming.directory.SchemaViolationException
 */
public class SchemaViolationException extends NamingException {

	public SchemaViolationException(javax.naming.directory.SchemaViolationException cause) {
		super(cause);
	}

}

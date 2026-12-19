/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.core;

import org.springframework.ldap.NamingException;

/**
 * Thrown by a {@link ContextMapperCallbackHandler} when it cannot retrieve an object from
 * the given <code>Binding</code>.
 *
 * @author Ulrik Sandberg
 * @since 1.2
 */
public class ObjectRetrievalException extends NamingException {

	/**
	 * Create a new ObjectRetrievalException.
	 * @param msg the detail message
	 *
	 */
	public ObjectRetrievalException(String msg) {
		super(msg);
	}

	/**
	 * Create a new ObjectRetrievalException.
	 * @param msg the detail message
	 * @param cause the root cause (if any)
	 */
	public ObjectRetrievalException(String msg, Throwable cause) {
		super(msg, cause);
	}

}

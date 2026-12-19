/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.control;

import org.jspecify.annotations.NullUnmarked;

import org.springframework.ldap.NamingException;

/**
 * Thrown by an AbstractRequestControlDirContextProcessor when it cannot create a request
 * control.
 *
 * @author Ulrik Sandberg
 * @since 1.2
 * @deprecated this is no longer used in any non-deprecated Spring LDAP classes
 */
@Deprecated
@NullUnmarked
public class CreateControlFailedException extends NamingException {

	/**
	 * Create a new CreateControlFailedException.
	 * @param msg the detail message
	 */
	public CreateControlFailedException(String msg) {
		super(msg);
	}

	/**
	 * Create a new CreateControlFailedException.
	 * @param msg the detail message
	 * @param cause the root cause (if any)
	 */
	public CreateControlFailedException(String msg, Throwable cause) {
		super(msg, cause);
	}

}

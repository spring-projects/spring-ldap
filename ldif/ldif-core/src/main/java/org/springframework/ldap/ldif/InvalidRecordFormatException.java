/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.ldif;

import org.springframework.ldap.NamingException;

/**
 * Thrown whenever a parsed record does not conform to LDAP specifications.
 *
 * @author Keith Barlow
 *
 */
public class InvalidRecordFormatException extends NamingException {

	private static final long serialVersionUID = -5047874723621065139L;

	/**
	 * Create a new exception with the given message.
	 * @param msg
	 */
	public InvalidRecordFormatException(String msg) {
		super(msg);
	}

	/**
	 * Create a new exception with the given cause.
	 * @param cause
	 */
	public InvalidRecordFormatException(Throwable cause) {
		super(cause);
	}

	/**
	 * Create a new exception with the given message and cause.
	 * @param msg
	 * @param cause
	 */
	public InvalidRecordFormatException(String msg, Throwable cause) {
		super(msg, cause);
	}

}

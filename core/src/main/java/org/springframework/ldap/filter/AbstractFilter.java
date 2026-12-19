/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.filter;

/**
 * Convenience class that implements most of the methods in the Filter interface.
 *
 * @author Adam Skogman
 */
public abstract class AbstractFilter implements Filter {

	private static final int DEFAULT_BUFFER_SIZE = 256;

	@Override
	public String encode() {
		StringBuffer buf = new StringBuffer(DEFAULT_BUFFER_SIZE);
		buf = encode(buf);
		return buf.toString();
	}

	@Override
	public String toString() {
		return encode();
	}

}

/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.pool2;

import javax.naming.directory.DirContext;

import org.springframework.ldap.core.ContextSource;

/**
 * An enum representing the two types of {@link DirContext}s that can be returned by a
 * {@link ContextSource}.
 *
 * @author Eric Dalquist
 */
public final class DirContextType {

	private String name;

	private DirContextType(String name) {
		this.name = name;
	}

	public String toString() {
		return this.name;
	}

	/**
	 * The type of {@link DirContext} returned by
	 * {@link ContextSource#getReadOnlyContext()}.
	 */
	public static final DirContextType READ_ONLY = new DirContextType("READ_ONLY");

	/**
	 * The type of {@link DirContext} returned by
	 * {@link ContextSource#getReadWriteContext()}.
	 */
	public static final DirContextType READ_WRITE = new DirContextType("READ_WRITE");

}

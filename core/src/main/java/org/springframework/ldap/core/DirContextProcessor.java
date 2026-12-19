/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.core;

import javax.naming.NamingException;
import javax.naming.directory.DirContext;

/**
 * Interface to be called in search by {@link LdapTemplate} before and after the actual
 * search and enumeration traversal. Implementations may be used to apply search controls
 * on the <code>Context</code> and retrieve the results of such controls afterwards.
 *
 * @author Mattias Hellborg Arthursson
 * @author Ulrik Sandberg
 */
public interface DirContextProcessor {

	/**
	 * Perform pre-processing on the supplied DirContext.
	 * @param ctx the <code>DirContext</code> instance.
	 * @throws NamingException if thrown by the underlying operation.
	 */
	void preProcess(DirContext ctx) throws NamingException;

	/**
	 * Perform post-processing on the supplied <code>DirContext</code>.
	 * @param ctx the <code>DirContext</code> instance.
	 * @throws NamingException if thrown by the underlying operation.
	 */
	void postProcess(DirContext ctx) throws NamingException;

}

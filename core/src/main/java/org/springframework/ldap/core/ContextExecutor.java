/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.core;

import javax.naming.NamingException;
import javax.naming.directory.DirContext;

import org.jspecify.annotations.Nullable;

/**
 * Interface for delegating an actual operation to be performed on a
 * <code>DirContext</code>. For searches, use {@link SearchExecutor} in stead. A typical
 * usage of this interface could be e.g.:
 *
 * <pre>
 * ContextExecutor executor = new ContextExecutor() {
 *	 public Object executeWithContext(DirContext ctx) throws NamingException {
 *		 return ctx.lookup(dn);
 *	 }
 * };
 * </pre>
 *
 * @author Mattias Hellborg Arthursson
 * @see LdapTemplate#executeReadOnly(ContextExecutor)
 * @see LdapTemplate#executeReadWrite(ContextExecutor)
 */
public interface ContextExecutor<T extends @Nullable Object> {

	/**
	 * Perform any operation on the context.
	 * @param ctx the DirContext to perform the operation on.
	 * @return any object resulting from the operation - might be null.
	 * @throws NamingException if the operation resulted in one.
	 */
	T executeWithContext(DirContext ctx) throws NamingException;

}

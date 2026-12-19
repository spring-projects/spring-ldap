/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.core;

import javax.naming.directory.DirContext;

import org.springframework.ldap.NamingException;

/**
 * A <code>ContextSource</code> is responsible for configuring and creating
 * <code>DirContext</code> instances. It is typically used from {@link LdapTemplate} to
 * acquiring contexts for LDAP operations, but may be used standalone to perform LDAP
 * authentication.
 *
 * @author Adam Skogman
 * @author Mattias Hellborg Arthursson
 * @see org.springframework.ldap.core.LdapTemplate
 */
public interface ContextSource {

	/**
	 * Gets a read-only <code>DirContext</code>. The returned <code>DirContext</code> must
	 * be possible to perform read-only operations on.
	 * @return A DirContext instance, never null.
	 * @throws NamingException if some error occurs creating an DirContext.
	 */
	DirContext getReadOnlyContext() throws NamingException;

	/**
	 * Gets a read-write <code>DirContext</code> instance.
	 * @return A <code>DirContext</code> instance, never <code>null</code>.
	 * @throws NamingException if some error occurs creating an <code>DirContext</code>.
	 */
	DirContext getReadWriteContext() throws NamingException;

	/**
	 * Gets a <code>DirContext</code> instance authenticated using the supplied principal
	 * and credentials. Typically to be used for plain authentication purposes.
	 * <strong>Note</strong> that this method will never make use of native Java LDAP
	 * pooling, even though this instance is configured to do so. This is to force
	 * password changes in the target directory to take effect as soon as possible.
	 * @param principal The principal (typically a distinguished name of a user in the
	 * LDAP tree) to use for authentication.
	 * @param credentials The credentials to use for authentication.
	 * @return an authenticated <code>DirContext</code> instance, never <code>null</code>.
	 * @since 1.3
	 */
	DirContext getContext(String principal, String credentials) throws NamingException;

}

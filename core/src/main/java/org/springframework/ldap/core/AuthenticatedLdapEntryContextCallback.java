/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.core;

import javax.naming.directory.DirContext;

/**
 * Callback interface to be used in the authentication methods in {@link LdapOperations}
 * for performing operations on individually authenticated contexts.
 *
 * @author Mattias Hellborg Arthursson
 * @since 1.3
 */
public interface AuthenticatedLdapEntryContextCallback {

	/**
	 * Perform some LDAP operation on the supplied authenticated <code>DirContext</code>
	 * instance. The target context will be automatically closed.
	 * @param ctx the <code>DirContext</code> instance to perform an operation on.
	 * @param ldapEntryIdentification the identification of the LDAP entry used to
	 * authenticate the supplied <code>DirContext</code>.
	 */
	void executeWithContext(DirContext ctx, LdapEntryIdentification ldapEntryIdentification);

}

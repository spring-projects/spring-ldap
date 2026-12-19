/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.core.support;

import javax.naming.NamingException;
import javax.naming.directory.DirContext;

import org.springframework.ldap.core.AuthenticatedLdapEntryContextCallback;
import org.springframework.ldap.core.AuthenticatedLdapEntryContextMapper;
import org.springframework.ldap.core.DirContextOperations;
import org.springframework.ldap.core.LdapEntryIdentification;
import org.springframework.ldap.support.LdapUtils;

/**
 * Attempts to perform an LDAP operation in the authenticated context, because Active
 * Directory might allow bind with incorrect password (specifically empty password), and
 * later refuse operations. We want to fail fast when authenticating.
 * {@link #mapWithContext(javax.naming.directory.DirContext, org.springframework.ldap.core.LdapEntryIdentification)}
 * returns the {@link DirContextOperations} instance that results from the lookup
 * operation. This instance can be used to obtain information regarding the authenticated
 * user.
 *
 * @author Hugo Josefson
 * @author Mattias Hellborg Arthursson
 * @since 1.3.1
 */
public class LookupAttemptingCallback
		implements AuthenticatedLdapEntryContextCallback, AuthenticatedLdapEntryContextMapper<DirContextOperations> {

	@Override
	public void executeWithContext(DirContext ctx, LdapEntryIdentification ldapEntryIdentification) {
		mapWithContext(ctx, ldapEntryIdentification);
	}

	@Override
	public DirContextOperations mapWithContext(DirContext ctx, LdapEntryIdentification ldapEntryIdentification) {
		try {
			return (DirContextOperations) ctx.lookup(ldapEntryIdentification.getRelativeName());
		}
		catch (NamingException ex) {
			// rethrow, because we aren't allowed to throw checked exceptions.
			throw LdapUtils.convertLdapException(ex);
		}
	}

}

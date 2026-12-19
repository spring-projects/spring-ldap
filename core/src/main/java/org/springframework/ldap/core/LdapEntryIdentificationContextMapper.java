/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.core;

import org.springframework.ldap.support.LdapUtils;

/**
 * <code>ContextMapper</code> implementation that maps the found entries to the
 * {@link LdapEntryIdentification} of each respective entry.
 *
 * @author Mattias Hellborg Arthursson
 * @since 1.3
 */
public class LdapEntryIdentificationContextMapper implements ContextMapper<LdapEntryIdentification> {

	public LdapEntryIdentification mapFromContext(Object ctx) {
		DirContextOperations adapter = (DirContextOperations) ctx;
		return new LdapEntryIdentification(LdapUtils.newLdapName(adapter.getNameInNamespace()),
				LdapUtils.newLdapName(adapter.getDn()));
	}

}

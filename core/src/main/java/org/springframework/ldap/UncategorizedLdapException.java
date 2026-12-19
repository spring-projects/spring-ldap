/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap;

import org.jspecify.annotations.Nullable;

/**
 * NamingException to be thrown when no other matching subclass is found.
 *
 * @author Ulrik Sandberg
 * @since 1.2
 */
public class UncategorizedLdapException extends NamingException {

	public UncategorizedLdapException(@Nullable String msg) {
		super(msg);
	}

	public UncategorizedLdapException(@Nullable String msg, @Nullable Throwable cause) {
		super(msg, cause);
	}

	public UncategorizedLdapException(@Nullable Throwable cause) {
		super("Uncategorized exception occurred during LDAP processing", cause);
	}

}

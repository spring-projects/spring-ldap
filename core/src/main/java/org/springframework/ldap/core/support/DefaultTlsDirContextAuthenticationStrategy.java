/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.core.support;

import javax.naming.Context;
import javax.naming.NamingException;
import javax.naming.ldap.LdapContext;

import org.jspecify.annotations.Nullable;

import org.springframework.ldap.AuthenticationException;
import org.springframework.util.StringUtils;

/**
 * Default implementation of TLS authentication. Applies <code>SIMPLE</code>
 * authentication on top of the negotiated TLS session. Refer to
 * {@link AbstractTlsDirContextAuthenticationStrategy} for configuration options.
 * <p>
 * Because <code>SIMPLE</code> authentication verifies a DN and password, this is the
 * strategy to use to authenticate users over TLS. Use
 * {@link ExternalTlsDirContextAuthenticationStrategy} only for the connection that the
 * application itself makes.
 *
 * @author Mattias Hellborg Arthursson
 * @see AbstractTlsDirContextAuthenticationStrategy
 * @see AbstractContextSource
 */
public class DefaultTlsDirContextAuthenticationStrategy extends AbstractTlsDirContextAuthenticationStrategy {

	private static final String SIMPLE_AUTHENTICATION = "simple";

	protected void applyAuthentication(LdapContext ctx, @Nullable String userDn, @Nullable String password)
			throws NamingException {
		if (StringUtils.hasLength(userDn) && !StringUtils.hasLength(password)) {
			throw new AuthenticationException(
					new javax.naming.AuthenticationException("password must be provided when userDn is set"));
		}
		ctx.addToEnvironment(Context.SECURITY_AUTHENTICATION, SIMPLE_AUTHENTICATION);
		ctx.addToEnvironment(Context.SECURITY_PRINCIPAL, userDn);
		ctx.addToEnvironment(Context.SECURITY_CREDENTIALS, password);
		// Force a server call as we have updated the environment (gh-430, gh-502)
		ctx.lookup("");
	}

}

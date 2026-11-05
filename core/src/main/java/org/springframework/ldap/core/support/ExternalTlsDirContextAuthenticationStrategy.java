/*
 * Copyright 2006-present the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.springframework.ldap.core.support;

import java.util.concurrent.atomic.AtomicBoolean;

import javax.naming.Context;
import javax.naming.NamingException;
import javax.naming.ldap.LdapContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.util.StringUtils;

/**
 * {@link DirContextAuthenticationStrategy} for using TLS and external (SASL)
 * authentication. This implementation requires a client certificate to be pointed out
 * using system variables, as described
 * <a href="https://java.sun.com/products/jndi/tutorial/ldap/ext/starttls.html" >here</a>.
 * Refer to {@link AbstractTlsDirContextAuthenticationStrategy} for other configuration
 * options.
 * <p>
 * This strategy is intended for the connection that the application itself makes to the
 * LDAP server, that is, the contexts returned by
 * {@link AbstractContextSource#getReadOnlyContext()} and
 * {@link AbstractContextSource#getReadWriteContext()}. The client certificate identifies
 * the application; it says nothing about a user, so any user DN and password given to
 * this strategy are ignored. To authenticate a user, use a
 * {@link DefaultTlsDirContextAuthenticationStrategy} (or a
 * {@link SimpleDirContextAuthenticationStrategy}). When a {@link AbstractContextSource}
 * is configured with this strategy, its
 * {@link AbstractContextSource#getContext(String, String)} authenticates the user with a
 * {@link DefaultTlsDirContextAuthenticationStrategy} that has the same TLS settings, or
 * with the strategy given to
 * {@link AbstractContextSource#setPrincipalAuthenticationStrategy}.
 *
 * @author Mattias Hellborg Arthursson
 * @see AbstractTlsDirContextAuthenticationStrategy
 * @see AbstractContextSource
 */
public class ExternalTlsDirContextAuthenticationStrategy extends AbstractTlsDirContextAuthenticationStrategy {

	private static final String EXTERNAL_AUTHENTICATION = "EXTERNAL";

	private final Logger logger = LoggerFactory.getLogger(ExternalTlsDirContextAuthenticationStrategy.class);

	private final AtomicBoolean warnedAboutUserDn = new AtomicBoolean();

	protected void applyAuthentication(LdapContext ctx, String userDn, String password) throws NamingException {
		if (StringUtils.hasLength(userDn) && this.warnedAboutUserDn.compareAndSet(false, true)) {
			this.logger.warn("A user DN was given to " + getClass().getSimpleName() + ", which ignores it and "
					+ "the password: EXTERNAL authenticates the application with its client certificate, not "
					+ "a user. This strategy does not verify anyone's credentials, so do not use it to "
					+ "authenticate users, for example with LdapTemplate#authenticate or "
					+ "ContextSource#getContext(String, String). Configure a separate ContextSource with "
					+ "a DefaultTlsDirContextAuthenticationStrategy for that. This is logged once.");
		}
		ctx.addToEnvironment(Context.SECURITY_AUTHENTICATION, EXTERNAL_AUTHENTICATION);
	}

}

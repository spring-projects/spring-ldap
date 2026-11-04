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

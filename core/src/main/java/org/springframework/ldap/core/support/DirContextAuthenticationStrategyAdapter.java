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

import java.util.Hashtable;

import javax.naming.NamingException;
import javax.naming.directory.DirContext;

import org.springframework.ldap.support.LdapUtils;

/**
 * An adapter that maps {@link NamingException}s to
 * {@link org.springframework.ldap.NamingException}s.
 */
class DirContextAuthenticationStrategyAdapter implements DirContextAuthenticationStrategy {

	DirContextAuthenticationStrategy delegate = new SimpleDirContextAuthenticationStrategy();

	@Override
	public void setupEnvironment(Hashtable<String, Object> env, String principals, String credentials) {
		try {
			this.delegate.setupEnvironment(env, principals, credentials);
		}
		catch (NamingException ex) {
			throw LdapUtils.convertLdapException(ex);
		}
	}

	@Override
	public DirContext processContextAfterCreation(DirContext ctx, String principals, String credentials) {
		try {
			return this.delegate.processContextAfterCreation(ctx, principals, credentials);
		}
		catch (NamingException ex) {
			LdapUtils.closeContext(ctx);
			throw LdapUtils.convertLdapException(ex);
		}
	}

}

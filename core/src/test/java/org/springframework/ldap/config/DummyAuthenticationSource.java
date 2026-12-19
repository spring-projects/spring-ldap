/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.config;

import org.springframework.ldap.core.AuthenticationSource;

/**
 * @author Mattias Hellborg Arthursson
 */
public class DummyAuthenticationSource implements AuthenticationSource {

	@Override
	public String getPrincipal() {
		throw new UnsupportedOperationException();
	}

	@Override
	public String getCredentials() {
		throw new UnsupportedOperationException();
	}

}

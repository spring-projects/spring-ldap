/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.config;

import java.util.Hashtable;

import javax.naming.NamingException;
import javax.naming.directory.DirContext;

import org.jspecify.annotations.NullUnmarked;

import org.springframework.ldap.core.support.DirContextAuthenticationStrategy;

/**
 * @author Mattias Hellborg Arthursson
 */
@NullUnmarked
public class DummyAuthenticationStrategy implements DirContextAuthenticationStrategy {

	@Override
	public void setupEnvironment(Hashtable<String, Object> env, String userDn, String password) throws NamingException {
		throw new UnsupportedOperationException();
	}

	@Override
	public DirContext processContextAfterCreation(DirContext ctx, String userDn, String password)
			throws NamingException {
		throw new UnsupportedOperationException();
	}

}

/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.core.support.ldap294;

import java.util.Hashtable;

import javax.naming.NamingException;
import javax.naming.directory.DirContext;

import org.junit.jupiter.api.Test;

import org.springframework.ldap.core.support.AbstractContextSource;

/**
 * These tests just ensure that the subclass compiles
 *
 * @author Rob Winch
 *
 */
public class Ldap294Tests {

	@Test
	public void concerteContextSourceCanAccessPasswordAndUserDn() {
	}

	static class ConcerteContextSource extends AbstractContextSource {

		@Override
		protected DirContext getDirContextInstance(Hashtable<String, Object> environment) throws NamingException {
			// Verify a subclass outside of package scope can access password
			// and userDn since Spring Security needs to be able to access these
			// properties.
			String pass = super.getPassword();
			String userDn = super.getUserDn();
			return null;
		}

	}

}

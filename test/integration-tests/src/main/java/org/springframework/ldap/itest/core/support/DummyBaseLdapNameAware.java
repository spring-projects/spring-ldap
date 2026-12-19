/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.itest.core.support;

import javax.naming.ldap.LdapName;

import org.springframework.ldap.core.support.BaseLdapNameAware;

/**
 * A dummy {@link BaseLdapNameAware} implementation for use in tests.
 *
 * @author Mattias Hellborg Arthursson
 */
public class DummyBaseLdapNameAware implements BaseLdapNameAware {

	private LdapName baseLdapPath;

	@Override
	public void setBaseLdapPath(LdapName baseLdapPath) {
		this.baseLdapPath = baseLdapPath;
	}

	public LdapName getBaseLdapPath() {
		return this.baseLdapPath;
	}

}

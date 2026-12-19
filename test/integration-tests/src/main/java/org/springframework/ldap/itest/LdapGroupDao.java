/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.itest;

import javax.naming.Name;

import org.springframework.ldap.core.DistinguishedName;
import org.springframework.ldap.core.support.BaseLdapPathAware;

/**
 * A test DAO for looking up group membership by distinguished name.
 *
 * @author Mattias Hellborg Arthursson
 */
public class LdapGroupDao implements BaseLdapPathAware {

	private Name basePath;

	public LdapGroupDao() {
		super();
	}

	public void setBaseLdapPath(DistinguishedName baseLdapPath) {
		this.basePath = baseLdapPath;
	}

	public Name getBasePath() {
		return this.basePath;
	}

}

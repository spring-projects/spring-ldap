/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.itest.core.support;

import org.springframework.ldap.core.DistinguishedName;
import org.springframework.ldap.core.support.BaseLdapPathAware;

/**
 * Dummy implementation of {@link BaseLdapPathAware}.
 *
 * @author Mattias Hellborg Arthursson
 */
public class DummyBaseLdapPathAware implements BaseLdapPathAware {

	private DistinguishedName base;

	public void setBaseLdapPath(DistinguishedName baseLdapPath) {
		this.base = baseLdapPath;
	}

	public DistinguishedName getBase() {
		return this.base;
	}

}

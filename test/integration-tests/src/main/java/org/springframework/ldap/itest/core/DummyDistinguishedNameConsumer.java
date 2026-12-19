/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.itest.core;

import org.springframework.ldap.core.DistinguishedName;

/**
 * Dummy implementation of a class that has a {@link DistinguishedName} setter, used for
 * testing purposes.
 *
 * @author Mattias Hellborg Arthursson
 */
public class DummyDistinguishedNameConsumer {

	private DistinguishedName distinguishedName;

	public DistinguishedName getDistinguishedName() {
		return this.distinguishedName;
	}

	public void setDistinguishedName(DistinguishedName distinguishedName) {
		this.distinguishedName = distinguishedName;
	}

}

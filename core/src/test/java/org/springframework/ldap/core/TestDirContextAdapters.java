/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.core;

import javax.naming.Name;

final class TestDirContextAdapters {

	private TestDirContextAdapters() {

	}

	static DirContextAdapter forUpdate(Name dn) {
		return forUpdate(dn, TestNameAwareAttributes.attributes());
	}

	static DirContextAdapter forUpdate(Name dn, NameAwareAttributes attributes) {
		DirContextAdapter adapter = new DirContextAdapter(attributes, dn);
		adapter.setUpdateMode(true);
		return adapter;
	}

}

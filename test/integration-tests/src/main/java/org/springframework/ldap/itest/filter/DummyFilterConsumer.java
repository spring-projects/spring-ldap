/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.itest.filter;

import org.springframework.ldap.filter.Filter;

/**
 * Dummy class to test Filter property editor.
 *
 * @author Mattias Hellborg Arthursson
 */
public class DummyFilterConsumer {

	private Filter filter;

	public Filter getFilter() {
		return this.filter;
	}

	public void setFilter(Filter filter) {
		this.filter = filter;
	}

}

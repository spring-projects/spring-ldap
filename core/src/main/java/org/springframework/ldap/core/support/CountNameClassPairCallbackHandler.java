/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.core.support;

import javax.naming.NameClassPair;

import org.springframework.ldap.core.NameClassPairCallbackHandler;

/**
 * A {@link NameClassPairCallbackHandler} for counting all returned entries.
 *
 * @author Mattias Hellborg Arthursson
 *
 */
public class CountNameClassPairCallbackHandler implements NameClassPairCallbackHandler {

	private int noOfRows = 0;

	/**
	 * Get the number of rows that was returned by the search.
	 * @return the number of entries that have been handled.
	 */
	public int getNoOfRows() {
		return this.noOfRows;
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see org.springframework.ldap.SearchResultCallbackHandler#handleSearchResult(javax.
	 * naming.directory.SearchResult)
	 */
	public void handleNameClassPair(NameClassPair nameClassPair) {
		this.noOfRows++;
	}

}

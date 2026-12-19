/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.control;

import java.util.List;

import org.jspecify.annotations.NullUnmarked;

/**
 * Bean to encapsulate a result List and a {@link PagedResultsCookie} to use for returning
 * the results when using {@link PagedResultsRequestControl}.
 *
 * @author Mattias Hellborg Arthursson
 * @author Ulrik Sandberg
 * @deprecated Use PagedResultsDirContextProcessor instead.
 */
@Deprecated
@NullUnmarked
public class PagedResult {

	private List<?> resultList;

	private PagedResultsCookie cookie;

	/**
	 * Constructs a PagedResults using the supplied List and {@link PagedResultsCookie}.
	 * @param resultList the result list.
	 * @param cookie the cookie.
	 */
	public PagedResult(List<?> resultList, PagedResultsCookie cookie) {
		this.resultList = resultList;
		this.cookie = cookie;
	}

	/**
	 * Get the cookie.
	 * @return the cookie.
	 */
	public PagedResultsCookie getCookie() {
		return this.cookie;
	}

	/**
	 * Get the result list.
	 * @return the result list.
	 */
	public List<?> getResultList() {
		return this.resultList;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}

		PagedResult that = (PagedResult) o;

		if ((this.cookie != null) ? !this.cookie.equals(that.cookie) : that.cookie != null) {
			return false;
		}
		if ((this.resultList != null) ? !this.resultList.equals(that.resultList) : that.resultList != null) {
			return false;
		}

		return true;
	}

	@Override
	public int hashCode() {
		int result = (this.resultList != null) ? this.resultList.hashCode() : 0;
		result = 31 * result + ((this.cookie != null) ? this.cookie.hashCode() : 0);
		return result;
	}

}

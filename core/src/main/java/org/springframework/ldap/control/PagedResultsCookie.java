/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.control;

import java.util.Arrays;

import javax.naming.ldap.PagedResultsControl;

import org.jspecify.annotations.NullUnmarked;

/**
 * Wrapper class for the cookie returned when using the {@link PagedResultsControl}.
 *
 * @author Mattias Hellborg Arthursson
 * @author Ulrik Sandberg
 * @deprecated please use the response holder in
 * {@link PagedResultsControlExchangeDirContextProcessor}
 */
@Deprecated
@NullUnmarked
public class PagedResultsCookie {

	private byte[] cookie;

	/**
	 * Constructor.
	 * @param cookie the cookie returned by a PagedResultsResponseControl.
	 */
	public PagedResultsCookie(byte[] cookie) {
		if (cookie != null) {
			this.cookie = Arrays.copyOf(cookie, cookie.length);
		}
		else {
			this.cookie = null;
		}
	}

	/**
	 * Get the cookie.
	 * @return the cookie. This value may be <code>null</code>, indicating that there are
	 * no more requests, or that the control wasn't supported by the server.
	 */
	public byte[] getCookie() {
		if (this.cookie != null) {
			return Arrays.copyOf(this.cookie, this.cookie.length);
		}
		else {
			return null;
		}
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}

		PagedResultsCookie that = (PagedResultsCookie) o;

		if (!Arrays.equals(this.cookie, that.cookie)) {
			return false;
		}

		return true;
	}

	@Override
	public int hashCode() {
		return (this.cookie != null) ? Arrays.hashCode(this.cookie) : 0;
	}

}

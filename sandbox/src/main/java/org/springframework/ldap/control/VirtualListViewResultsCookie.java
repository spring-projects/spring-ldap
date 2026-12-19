/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.control;

import org.jspecify.annotations.NullUnmarked;

/**
 * Wrapper class for the cookie returned when using the
 * {@link com.sun.jndi.ldap.ctl.VirtualListViewControl}.
 *
 * @author Ulrik Sandberg
 * @deprecated no longer used by any non-deprecated class
 */
@Deprecated
@NullUnmarked
public class VirtualListViewResultsCookie {

	private byte[] cookie;

	private int contentCount;

	private int targetPosition;

	/**
	 * Constructor.
	 * @param cookie the cookie returned by a VirtualListViewResponseControl.
	 * @param targetPosition TODO
	 * @param contentCount TODO
	 */
	public VirtualListViewResultsCookie(byte[] cookie, int targetPosition, int contentCount) {
		this.cookie = cookie;
		this.targetPosition = targetPosition;
		this.contentCount = contentCount;
	}

	/**
	 * Get the cookie.
	 * @return the cookie.
	 */
	public byte[] getCookie() {
		return this.cookie;
	}

	public int getContentCount() {
		return this.contentCount;
	}

	public int getTargetPosition() {
		return this.targetPosition;
	}

}

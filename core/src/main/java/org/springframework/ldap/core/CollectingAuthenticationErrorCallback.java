/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.core;

import org.jspecify.annotations.Nullable;

/**
 * Convenience implementation of AuthenticationErrorCallback that stores the given
 * exception and provides a method for retrieving it. The caller of the authenticate
 * method can provide an instance of this class as an error callback. If the
 * authentication fails, the caller can ask the callback instance for the actual
 * authentication exception.
 *
 * @author Ulrik Sandberg
 * @since 1.3.1
 */
public final class CollectingAuthenticationErrorCallback implements AuthenticationErrorCallback {

	private @Nullable Exception error;

	/*
	 * (non-Javadoc)
	 *
	 * @see org.springframework.ldap.core.AuthenticationErrorCallback#execute(java
	 * .lang.Exception)
	 */
	public void execute(Exception e) {
		this.error = e;
	}

	/**
	 * Return the collected exception.
	 * @return the collected exception
	 */
	public @Nullable Exception getError() {
		return this.error;
	}

	/**
	 * Check whether this callback has collected an error.
	 * @return <code>true</code> if an error has been collected, <code>false</code>
	 * otherwise.
	 */
	public boolean hasError() {
		return this.error != null;
	}

}

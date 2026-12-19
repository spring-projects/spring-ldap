/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.pool;

/**
 * The action to take when the pool is exhausted and a context is requested.
 *
 * @author Mattias Hellborg Arthursson
 */
public enum PoolExhaustedAction {

	FAIL((byte) 0), BLOCK((byte) 1), GROW((byte) 2);

	private final byte value;

	PoolExhaustedAction(byte value) {
		this.value = value;
	}

	public byte getValue() {
		return this.value;
	}

}

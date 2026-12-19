/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.odm.core.impl;

import java.util.Locale;

import org.springframework.util.Assert;

// A case independent String wrapper.
/* package */ final class CaseIgnoreString implements Comparable<CaseIgnoreString> {

	private final String string;

	private final int hashCode;

	CaseIgnoreString(String string) {
		Assert.notNull(string, "string must not be null");
		this.string = string;
		this.hashCode = string.toUpperCase(Locale.ROOT).hashCode();
	}

	@Override
	public boolean equals(Object other) {
		return other instanceof CaseIgnoreString && ((CaseIgnoreString) other).string.equalsIgnoreCase(this.string);
	}

	@Override
	public int hashCode() {
		return this.hashCode;
	}

	@Override
	public int compareTo(CaseIgnoreString other) {
		CaseIgnoreString cis = other;
		return String.CASE_INSENSITIVE_ORDER.compare(this.string, cis.string);
	}

	@Override
	public String toString() {
		return this.string;
	}

}

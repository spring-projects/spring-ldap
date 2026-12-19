/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.config;

import org.jspecify.annotations.Nullable;
import org.w3c.dom.Element;

import org.springframework.util.StringUtils;

/**
 * Utility methods shared by the Spring LDAP namespace parsers.
 *
 * @author Mattias Hellborg Arthursson
 */
final class ParserUtils {

	static final String NAMESPACE = "http://www.springframework.org/schema/ldap";

	/**
	 * Not to be instantiated.
	 */
	private ParserUtils() {

	}

	static boolean getBoolean(Element element, String attribute, boolean defaultValue) {
		String theValue = element.getAttribute(attribute);
		if (StringUtils.hasText(theValue)) {
			return Boolean.valueOf(theValue);
		}

		return defaultValue;
	}

	static @Nullable String getStringNullableDefault(Element element, String attribute, @Nullable String defaultValue) {
		String theValue = element.getAttribute(attribute);
		if (StringUtils.hasText(theValue)) {
			return theValue;
		}

		return defaultValue;
	}

	static String getString(Element element, String attribute, String defaultValue) {
		String theValue = element.getAttribute(attribute);
		if (StringUtils.hasText(theValue)) {
			return theValue;
		}

		return defaultValue;
	}

	static int getInt(Element element, String attribute, int defaultValue) {
		String theValue = element.getAttribute(attribute);
		if (StringUtils.hasText(theValue)) {
			return Integer.parseInt(theValue);
		}

		return defaultValue;
	}

}

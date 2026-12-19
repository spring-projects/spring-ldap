/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.convert;

import org.springframework.core.convert.converter.ConverterRegistry;

/**
 * A utility class for working with Spring LDAP converters.
 *
 * @author Josh Cummings
 * @since 3.3
 */
public final class ConverterUtils {

	/**
	 * Register Spring LDAP's default converters to the given {@link ConverterRegistry}.
	 * @param registry the {@link ConverterRegistry} to configure
	 */
	public static void addDefaultConverters(ConverterRegistry registry) {
		registry.addConverter(new StringToNameConverter());
		registry.addConverter(new NameToStringConverter());
	}

	private ConverterUtils() {

	}

}

/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.convert;

import javax.naming.Name;

import org.springframework.core.convert.converter.Converter;
import org.springframework.ldap.support.LdapUtils;

/**
 * A converter from {@link String} to {@link Name}.
 *
 * <p>
 * Helpful for {@link org.springframework.ldap.odm.core.ObjectDirectoryMapper} for
 * converting fields. Also helpful when working with {@link Name} instances in Spring MVC
 * applications.
 *
 * @author Josh Cummings
 * @since 3.3
 */
public final class StringToNameConverter implements Converter<String, Name> {

	@Override
	public Name convert(String source) {
		return LdapUtils.newLdapName(source);
	}

}

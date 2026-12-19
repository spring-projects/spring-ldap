/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.odm.typeconversion.impl;

/**
 * Interface specifying the conversion between two classes.
 *
 * @author Paul Harvey &lt;paul.at.pauls-place.me.uk&gt;
 * @deprecated please use {@link org.springframework.core.convert.converter.Converter} and
 * {@link org.springframework.core.convert.ConversionService} directly
 */
@Deprecated
public interface Converter {

	/**
	 * Attempt to convert a given object to a named class.
	 * @param <T> The class to convert to.
	 * @param source The object to convert.
	 * @param toClass The class to convert to.
	 * @return The converted class or null if the conversion was not possible.
	 * @throws Exception Any exception may be thrown by a Converter on error.
	 */
	<T> T convert(Object source, Class<T> toClass) throws Exception;

}

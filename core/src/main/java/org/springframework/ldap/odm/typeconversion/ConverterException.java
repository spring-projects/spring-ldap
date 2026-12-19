/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.odm.typeconversion;

import org.springframework.ldap.NamingException;

/**
 * Thrown by the conversion framework to indicate an error condition - typically a failed
 * type conversion.
 *
 * @author Paul Harvey &lt;paul.at.pauls-place.me.uk&gt;
 * @deprecated please use {@link org.springframework.core.convert.ConversionException}
 */
@Deprecated
@SuppressWarnings("serial")
public final class ConverterException extends NamingException {

	public ConverterException(final String message) {
		super(message);
	}

	public ConverterException(final String message, final Throwable e) {
		super(message, e);
	}

}

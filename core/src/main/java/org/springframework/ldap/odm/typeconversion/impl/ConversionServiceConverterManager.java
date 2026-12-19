/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.odm.typeconversion.impl;

import javax.naming.Name;

import org.jspecify.annotations.Nullable;

import org.springframework.core.convert.ConversionService;
import org.springframework.core.convert.support.GenericConversionService;
import org.springframework.ldap.convert.ConverterUtils;
import org.springframework.ldap.odm.typeconversion.ConverterManager;
import org.springframework.ldap.support.LdapUtils;
import org.springframework.util.ClassUtils;
import org.springframework.util.ReflectionUtils;

/**
 * A {@link ConverterManager} implementation backed by a {@link ConversionService}.
 *
 * @author Mattias Hellborg Arthursson
 * @since 2.0
 * @deprecated Please use {@link ConversionService} directly and with
 * {@link ConverterUtils} to add Spring LDAP converters
 */
@Deprecated
public class ConversionServiceConverterManager implements ConverterManager {

	private ConversionService conversionService;

	private static final String DEFAULT_CONVERSION_SERVICE_CLASS = "org.springframework.core.convert.support.DefaultConversionService";

	public ConversionServiceConverterManager(ConversionService conversionService) {
		this.conversionService = conversionService;
	}

	public ConversionServiceConverterManager(GenericConversionService conversionService) {
		this.conversionService = conversionService;
	}

	public ConversionServiceConverterManager() {
		GenericConversionService genericConversionService = new GenericConversionService();
		ClassLoader defaultClassLoader = ClassUtils.getDefaultClassLoader();
		if (ClassUtils.isPresent(DEFAULT_CONVERSION_SERVICE_CLASS, defaultClassLoader)) {
			try {
				Class<?> clazz = ClassUtils.forName(DEFAULT_CONVERSION_SERVICE_CLASS, defaultClassLoader);
				genericConversionService = (GenericConversionService) clazz.newInstance();
			}
			catch (Exception ex) {
				ReflectionUtils.handleReflectionException(ex);
			}
		}
		genericConversionService.addConverter(new StringToNameConverter());
		this.conversionService = genericConversionService;
	}

	@Override
	public boolean canConvert(Class<?> fromClass, @Nullable String syntax, Class<?> toClass) {
		return this.conversionService.canConvert(fromClass, toClass);
	}

	@Override
	public <T> @Nullable T convert(Object source, @Nullable String syntax, Class<T> toClass) {
		return this.conversionService.convert(source, toClass);
	}

	public static final class NameToStringConverter
			implements org.springframework.core.convert.converter.Converter<Name, String> {

		@Override
		public String convert(Name source) {
			return source.toString();
		}

	}

	public static final class StringToNameConverter
			implements org.springframework.core.convert.converter.Converter<String, Name> {

		@Override
		public Name convert(String source) {
			return LdapUtils.newLdapName(source);
		}

	}

}

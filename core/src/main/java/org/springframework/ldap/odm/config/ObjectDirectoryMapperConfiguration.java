/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.odm.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Fallback;
import org.springframework.core.convert.ConversionService;
import org.springframework.ldap.convert.ConversionServiceBeanFactoryPostProcessor;
import org.springframework.ldap.odm.core.ObjectDirectoryMapper;
import org.springframework.ldap.odm.core.impl.DefaultObjectDirectoryMapper;

/**
 * Configuration class for {@link ObjectDirectoryMapper}.
 *
 * @author Josh Cummings
 * @since 3.3
 */
@Configuration(proxyBeanMethods = false)
public class ObjectDirectoryMapperConfiguration {

	@Bean
	static ConversionServiceBeanFactoryPostProcessor conversionServiceBeanPostProcessor() {
		return new ConversionServiceBeanFactoryPostProcessor();
	}

	@Bean
	@Fallback
	ObjectDirectoryMapper objectDirectoryMapper(ConversionService conversionService) {
		DefaultObjectDirectoryMapper objectDirectoryMapper = new DefaultObjectDirectoryMapper();
		objectDirectoryMapper.setConversionService(conversionService);
		return objectDirectoryMapper;
	}

}

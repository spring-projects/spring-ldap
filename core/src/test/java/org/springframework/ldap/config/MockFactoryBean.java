/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.config;

import org.springframework.beans.factory.config.AbstractFactoryBean;

import static org.mockito.Mockito.mock;

/**
 * @author Mattias Hellborg Arthursson
 */
public class MockFactoryBean extends AbstractFactoryBean<Object> {

	private final Class<?> clazz;

	public MockFactoryBean(Class<?> clazz) {
		this.clazz = clazz;
	}

	@Override
	public Class<?> getObjectType() {
		return this.clazz;
	}

	@Override
	protected Object createInstance() throws Exception {
		return mock(this.clazz);
	}

}

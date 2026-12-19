/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.core.support;

import io.micrometer.observation.ObservationRegistry;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.ldap.core.ContextSource;

/**
 * A {@link BeanPostProcessor} that makes any {@link ContextSource} bean observable by
 * Micrometer.
 *
 * @author Josh Cummings
 * @since 3.3
 */
public final class ContextSourceObservationPostProcessor implements BeanPostProcessor {

	private final ObjectProvider<ObservationRegistry> observationRegistry;

	public ContextSourceObservationPostProcessor(ObjectProvider<ObservationRegistry> observationRegistry) {
		this.observationRegistry = observationRegistry;
	}

	@Override
	public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
		if (bean instanceof ObservationContextSource) {
			return bean;
		}
		if (!(bean instanceof BaseLdapPathContextSource ldap)) {
			return bean;
		}
		ObservationRegistry observationRegistry = this.observationRegistry
			.getIfAvailable(() -> ObservationRegistry.NOOP);
		if (observationRegistry.isNoop()) {
			return bean;
		}
		return new ObservationContextSource(ldap, observationRegistry);
	}

}

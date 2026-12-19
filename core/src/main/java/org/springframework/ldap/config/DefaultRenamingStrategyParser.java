/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.config;

import java.util.Objects;

import org.w3c.dom.Element;

import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.support.AbstractBeanDefinition;
import org.springframework.beans.factory.support.BeanDefinitionBuilder;
import org.springframework.beans.factory.xml.BeanDefinitionParser;
import org.springframework.beans.factory.xml.ParserContext;
import org.springframework.ldap.transaction.compensating.support.DefaultTempEntryRenamingStrategy;

/**
 * Parses the {@code default-renaming-strategy} element.
 *
 * @author Mattias Hellborg Arthursson
 */
public class DefaultRenamingStrategyParser implements BeanDefinitionParser {

	private static final String ATT_TEMP_SUFFIX = "temp-suffix";

	@Override
	public BeanDefinition parse(Element element, ParserContext parserContext) {
		BeanDefinitionBuilder builder = BeanDefinitionBuilder
			.rootBeanDefinition(DefaultTempEntryRenamingStrategy.class);

		builder.addPropertyValue("tempSuffix",
				ParserUtils.getString(element, ATT_TEMP_SUFFIX, DefaultTempEntryRenamingStrategy.DEFAULT_TEMP_SUFFIX));

		AbstractBeanDefinition beanDefinition = builder.getBeanDefinition();
		BeanDefinition containingBeanDefinition = Objects.requireNonNull(parserContext.getContainingBeanDefinition());
		containingBeanDefinition.getPropertyValues().addPropertyValue("renamingStrategy", beanDefinition);

		return beanDefinition;
	}

}

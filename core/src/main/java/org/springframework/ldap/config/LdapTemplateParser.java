/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.config;

import org.w3c.dom.Element;

import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.parsing.BeanComponentDefinition;
import org.springframework.beans.factory.support.BeanDefinitionBuilder;
import org.springframework.beans.factory.xml.AbstractBeanDefinitionParser;
import org.springframework.beans.factory.xml.BeanDefinitionParser;
import org.springframework.beans.factory.xml.ParserContext;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.query.SearchScope;
import org.springframework.util.StringUtils;

/**
 * Parses the {@code ldap-template} element.
 *
 * @author Mattias Hellborg Arthursson
 */
public class LdapTemplateParser implements BeanDefinitionParser {

	private static final String ATT_COUNT_LIMIT = "count-limit";

	private static final String ATT_TIME_LIMIT = "time-limit";

	private static final String ATT_SEARCH_SCOPE = "search-scope";

	private static final String ATT_IGNORE_PARTIAL_RESULT = "ignore-partial-result";

	private static final String ATT_IGNORE_NAME_NOT_FOUND = "ignore-name-not-found";

	private static final String ATT_ODM_REF = "odm-ref";

	private static final String ATT_CONTEXT_SOURCE_REF = "context-source-ref";

	private static final String DEFAULT_ID = "ldapTemplate";

	private static final int DEFAULT_COUNT_LIMIT = 0;

	private static final int DEFAULT_TIME_LIMIT = 0;

	@Override
	public BeanDefinition parse(Element element, ParserContext parserContext) {
		BeanDefinitionBuilder builder = BeanDefinitionBuilder.rootBeanDefinition(LdapTemplate.class);

		String contextSourceRef = ParserUtils.getString(element, ATT_CONTEXT_SOURCE_REF,
				ContextSourceParser.DEFAULT_ID);
		builder.addPropertyReference("contextSource", contextSourceRef);
		builder.addPropertyValue("defaultCountLimit",
				ParserUtils.getInt(element, ATT_COUNT_LIMIT, DEFAULT_COUNT_LIMIT));
		builder.addPropertyValue("defaultTimeLimit", ParserUtils.getInt(element, ATT_TIME_LIMIT, DEFAULT_TIME_LIMIT));

		String searchScope = ParserUtils.getString(element, ATT_SEARCH_SCOPE, SearchScope.SUBTREE.toString());
		builder.addPropertyValue("defaultSearchScope", SearchScope.valueOf(searchScope).getId());
		builder.addPropertyValue("ignorePartialResultException",
				ParserUtils.getBoolean(element, ATT_IGNORE_PARTIAL_RESULT, false));
		builder.addPropertyValue("ignoreNameNotFoundException",
				ParserUtils.getBoolean(element, ATT_IGNORE_NAME_NOT_FOUND, false));

		String odmRef = element.getAttribute(ATT_ODM_REF);
		if (StringUtils.hasText(odmRef)) {
			builder.addPropertyReference("objectDirectoryMapper", odmRef);
		}

		String id = ParserUtils.getString(element, AbstractBeanDefinitionParser.ID_ATTRIBUTE, DEFAULT_ID);

		BeanDefinition beanDefinition = builder.getBeanDefinition();
		parserContext.registerBeanComponent(new BeanComponentDefinition(beanDefinition, id));

		return beanDefinition;
	}

}

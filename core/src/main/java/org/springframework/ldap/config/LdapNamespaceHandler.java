/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.config;

import org.springframework.beans.factory.xml.NamespaceHandlerSupport;

/**
 * Registers the bean definition parsers for the Spring LDAP namespace.
 *
 * @author Mattias Hellborg Arthursson
 * @author Rob Winch
 */
public class LdapNamespaceHandler extends NamespaceHandlerSupport {

	@Override
	public void init() {
		registerBeanDefinitionParser(Elements.CONTEXT_SOURCE, new ContextSourceParser());
		registerBeanDefinitionParser(Elements.LDAP_TEMPLATE, new LdapTemplateParser());
		registerBeanDefinitionParser(Elements.TRANSACTION_MANAGER, new TransactionManagerParser());
	}

}

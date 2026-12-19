/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.config;

/**
 * XML element name constants used by the Spring LDAP namespace parsers.
 *
 * @author Mattias Hellborg Arthursson
 * @author Anindya Chatterjee
 */
public abstract class Elements {

	public static final String CONTEXT_SOURCE = "context-source";

	public static final String POOLING = "pooling";

	public static final String POOLING2 = "pooling2";

	public static final String LDAP_TEMPLATE = "ldap-template";

	public static final String TRANSACTION_MANAGER = "transaction-manager";

	public static final String REPOSITORIES = "repositories";

	public static final String DEFAULT_RENAMING_STRATEGY = "default-renaming-strategy";

	public static final String DIFFERENT_SUBTREE_RENAMING_STRATEGY = "different-subtree-renaming-strategy";

}

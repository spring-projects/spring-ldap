/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.ldif.support;

import javax.naming.directory.Attribute;

/**
 * Interface defining the required methods for AttributeValidationPolicies.
 *
 * @author Keith Barlow
 * @deprecated in favor of {@link org.springframework.ldap.ldif.parser.StrictLdifParser},
 * which does not need it
 */
@Deprecated(since = "4.0.8")
public interface AttributeValidationPolicy {

	/**
	 * Validates attribute contained in the buffer and returns an LdapAttribute.
	 * @param buffer Buffer containing the line parsed from the resource.
	 * @return LdapAttribute representing the attribute parsed.
	 */
	Attribute parse(String buffer);

}

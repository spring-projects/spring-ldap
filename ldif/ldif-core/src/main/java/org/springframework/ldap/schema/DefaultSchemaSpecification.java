/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.schema;

import javax.naming.NamingException;

import org.springframework.ldap.core.LdapAttributes;

/**
 * DefaultSchemaSpecification does not validate objects at all - it simply returns true.
 * <p>
 * This specification is intended for cases where validation of the parsed entries is not
 * required.
 *
 * @author Keith Barlow
 *
 */
public class DefaultSchemaSpecification implements Specification<LdapAttributes> {

	/**
	 * Determines if the policy is satisfied by the supplied LdapAttributes object.
	 * @throws NamingException
	 */
	public boolean isSatisfiedBy(LdapAttributes record) throws NamingException {
		return true;
	}

}

/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.itest;

import org.springframework.ldap.core.DirContextOperations;
import org.springframework.ldap.core.support.AbstractContextMapper;

/**
 * Dummy implementation of ContextMapper for use in the integration tests and for
 * illustration purposes.
 *
 * @author Mattias Hellborg Arthursson
 */
public class PersonContextMapper extends AbstractContextMapper<Person> {

	protected Person doMapFromContext(DirContextOperations ctx) {
		Person person = new Person();
		person.setFullname(ctx.getStringAttribute("cn"));
		person.setLastname(ctx.getStringAttribute("sn"));
		person.setPhone(ctx.getStringAttribute("telephoneNumber"));
		person.setDescription(ctx.getStringAttribute("description"));

		return person;
	}

}

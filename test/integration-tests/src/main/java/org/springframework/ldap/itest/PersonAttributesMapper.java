/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.itest;

import javax.naming.NamingException;
import javax.naming.directory.Attributes;

import org.springframework.ldap.core.AttributesMapper;

/**
 * Dummy implementation of AttributesMapper for use in integration tests.
 *
 * @author Mattias Hellborg Arthursson
 *
 */
public class PersonAttributesMapper implements AttributesMapper<Person> {

	/**
	 * Maps the given attributes into a {@link Person} object.
	 *
	 * @see org.springframework.ldap.core.AttributesMapper#mapFromAttributes(javax.naming.directory.Attributes)
	 */
	public Person mapFromAttributes(Attributes attributes) throws NamingException {
		Person person = new Person();
		person.setFullname((String) attributes.get("cn").get());
		person.setLastname((String) attributes.get("sn").get());
		person.setPhone((String) attributes.get("telephoneNumber").get());
		person.setDescription((String) attributes.get("description").get());
		return person;
	}

}

/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.odm.core.impl;

import javax.naming.Name;

import org.springframework.ldap.odm.annotations.Attribute;
import org.springframework.ldap.odm.annotations.DnAttribute;
import org.springframework.ldap.odm.annotations.Entry;
import org.springframework.ldap.odm.annotations.Id;

/**
 * @author Mattias Hellborg Arthursson
 */
@Entry(objectClasses = { "inetOrgPerson", "organizationalPerson", "person", "top" })
public class UnitTestPersonWithIndexedDnAttributes {

	@Id
	private Name dn;

	@DnAttribute(value = "cn", index = 2)
	private String fullName;

	@DnAttribute(value = "ou", index = 1)
	private String company;

	@DnAttribute(value = "c", index = 0)
	private String country;

	@Attribute(name = "age")
	private Long age;

	public void setFullName(String fullName) {
		this.fullName = fullName;
	}

	public void setCompany(String company) {
		this.company = company;
	}

	public void setCountry(String country) {
		this.country = country;
	}

	public Long getAge() {
		return this.age;
	}

	public void setAge(Long age) {
		this.age = age;
	}

}

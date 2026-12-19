/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.odm.core.impl;

import java.util.List;

import javax.naming.Name;

import org.springframework.ldap.odm.annotations.Attribute;
import org.springframework.ldap.odm.annotations.DnAttribute;
import org.springframework.ldap.odm.annotations.Entry;
import org.springframework.ldap.odm.annotations.Id;
import org.springframework.ldap.odm.annotations.Transient;

/**
 * @author Mattias Hellborg Arthursson
 */
@Entry(objectClasses = { "inetOrgPerson", "organizationalPerson", "person", "top" })
public class UnitTestPerson {

	@Id
	private Name dn;

	@Attribute(name = "cn")
	@DnAttribute("cn")
	private String fullName;

	@Attribute(name = "sn")
	private String lastName;

	@Attribute(name = "description")
	private List<String> description;

	@Transient
	@DnAttribute("c")
	private String country;

	@Transient
	@DnAttribute("ou")
	private String company;

	// This should be automatically found
	private String telephoneNumber;

	// operational attribute (defined in https://tools.ietf.org/html/rfc4530)
	@Attribute(readonly = true)
	private String entryUUID;

}

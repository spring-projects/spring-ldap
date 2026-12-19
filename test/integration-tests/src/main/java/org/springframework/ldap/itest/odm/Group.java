/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.itest.odm;

import java.util.Set;

import javax.naming.Name;

import org.springframework.ldap.odm.annotations.Attribute;
import org.springframework.ldap.odm.annotations.DnAttribute;
import org.springframework.ldap.odm.annotations.Entry;
import org.springframework.ldap.odm.annotations.Id;

/**
 * An object-directory-mapped entry representing a {@code groupOfUniqueNames}.
 *
 * @author Mattias Hellborg Arthursson
 */
@Entry(objectClasses = { "top", "groupOfUniqueNames" }, base = "cn=groups")
public class Group {

	@Id
	private Name dn;

	@Attribute(name = "cn")
	@DnAttribute("cn")
	private String name;

	@Attribute(name = "uniqueMember")
	private Set<Name> members;

	public Name getDn() {
		return this.dn;
	}

	public void setDn(Name dn) {
		this.dn = dn;
	}

	public Set<Name> getMembers() {
		return this.members;
	}

	public void setMembers(Set<Name> members) {
		this.members = members;
	}

	public String getName() {
		return this.name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public void addMember(Name member) {
		this.members.add(member);
	}

	public void removeMember(Name member) {
		this.members.remove(member);
	}

}

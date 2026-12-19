/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.odm.core.impl;

import javax.naming.Name;

import org.springframework.ldap.odm.annotations.Attribute;
import org.springframework.ldap.odm.annotations.Attribute.Type;
import org.springframework.ldap.odm.annotations.Entry;
import org.springframework.ldap.odm.annotations.Id;

/**
 * @author Ngoc Nhan
 */
@Entry(objectClasses = { "inetOrgPerson", "organizationalPerson", "person", "top" })
public class UnitTestPersonBinaryType {

	@Id
	private Name dn;

	@Attribute(name = "testBytes", type = Type.BINARY)
	private byte[] testBytes;

	@Attribute(name = "testString", type = Type.BINARY)
	private String testString;

	public Name getDn() {
		return this.dn;
	}

	public void setDn(Name dn) {
		this.dn = dn;
	}

	public byte[] getTestBytes() {
		return this.testBytes;
	}

	public void setTestBytes(byte[] testBytes) {
		this.testBytes = testBytes;
	}

	public String getTestString() {
		return this.testString;
	}

	public void setTestString(String testString) {
		this.testString = testString;
	}

}

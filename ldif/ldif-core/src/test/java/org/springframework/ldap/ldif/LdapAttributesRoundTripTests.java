/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.ldif;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import javax.naming.NamingException;

import org.junit.jupiter.api.Test;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.ldap.core.LdapAttribute;
import org.springframework.ldap.core.LdapAttributes;
import org.springframework.ldap.ldif.parser.LdifParser;
import org.springframework.ldap.support.LdapUtils;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests that the LDIF written by {@link LdapAttributes#toString()} is read back as the
 * same single record.
 */
@SuppressWarnings("deprecation")
public class LdapAttributesRoundTripTests {

	@Test
	public void toStringWhenValueContainsLdifThenParsesAsOneRecordWithTheSameValue()
			throws IOException, NamingException {
		String value = "hello\nuserPassword: pwned\n\ndn: cn=injected,ou=people,dc=example,dc=com\n"
				+ "objectClass: top\ncn: injected";
		LdapAttributes entry = new LdapAttributes();
		entry.setName(LdapUtils.newLdapName("uid=mallory,ou=people,dc=example,dc=com"));
		entry.put(new LdapAttribute("objectClass", "inetOrgPerson"));
		entry.put(new LdapAttribute("uid", "mallory"));
		entry.put(new LdapAttribute("description", value));

		List<LdapAttributes> records = parse(entry.toString());

		assertThat(records).hasSize(1);
		LdapAttributes record = records.get(0);
		assertThat(record.get("userPassword")).isNull();
		assertThat(record.get("description").size()).isEqualTo(1);
		assertThat(new String((byte[]) record.get("description").get(), StandardCharsets.UTF_8)).isEqualTo(value);
	}

	@Test
	public void toStringWhenValueIsSafeThenParsesAsPlainValue() throws IOException, NamingException {
		LdapAttributes entry = new LdapAttributes();
		entry.setName(LdapUtils.newLdapName("uid=john,ou=people,dc=example,dc=com"));
		entry.put(new LdapAttribute("description", "Jürgen"));

		List<LdapAttributes> records = parse(entry.toString());

		assertThat(records).hasSize(1);
		assertThat(records.get(0).get("description").get()).isEqualTo("Jürgen");
	}

	private static List<LdapAttributes> parse(String ldif) throws IOException {
		LdifParser parser = new LdifParser(new ByteArrayResource(ldif.getBytes(StandardCharsets.UTF_8)));
		parser.open();
		List<LdapAttributes> records = new ArrayList<>();
		try {
			while (parser.hasMoreRecords()) {
				LdapAttributes record = parser.getRecord();
				if (record != null) {
					records.add(record);
				}
			}
		}
		finally {
			parser.close();
		}
		return records;
	}

}

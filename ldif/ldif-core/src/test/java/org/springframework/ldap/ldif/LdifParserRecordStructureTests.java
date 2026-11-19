/*
 * Copyright 2006-present the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.springframework.ldap.ldif;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.ldap.core.LdapAttributes;
import org.springframework.ldap.ldif.parser.LdifParser;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/**
 * Tests that {@link LdifParser} reads the structure of a record the way RFC 2849 defines
 * it.
 */
@SuppressWarnings("deprecation")
public class LdifParserRecordStructureTests {

	private LdifParser open(String ldif) throws IOException {
		LdifParser parser = new LdifParser(new ByteArrayResource(ldif.getBytes(StandardCharsets.UTF_8)));
		parser.open();
		return parser;
	}

	private LdapAttributes parseOne(String ldif) throws IOException {
		return open(ldif).getRecord();
	}

	@Test
	void secondDnInRecordIsRejected() throws Exception {
		String ldif = "dn: cn=a,dc=x\ncn: a\ndn: cn=b,dc=x\n\n";

		assertThatExceptionOfType(InvalidRecordFormatException.class).isThrownBy(() -> parseOne(ldif))
			.withMessageContaining("exactly one dn");
	}

	@Test
	void secondDnInDifferentCaseIsRejected() throws Exception {
		String ldif = "dn: cn=a,dc=x\ncn: a\nDN: cn=b,dc=x\n\n";

		assertThatExceptionOfType(InvalidRecordFormatException.class).isThrownBy(() -> parseOne(ldif));
	}

	@Test
	void secondDnAsBase64IsRejected() throws Exception {
		// Y249YixkYz14 is base-64 for cn=b,dc=x
		String ldif = "dn: cn=a,dc=x\ncn: a\ndn:: Y249YixkYz14\n\n";

		assertThatExceptionOfType(InvalidRecordFormatException.class).isThrownBy(() -> parseOne(ldif));
	}

	@Test
	void recordsWithoutBlankLineBetweenThemAreRejected() throws Exception {
		String ldif = "dn: cn=a,dc=x\ncn: a\ndn: cn=b,dc=x\ncn: b\n\n";

		assertThatExceptionOfType(InvalidRecordFormatException.class).isThrownBy(() -> parseOne(ldif));
	}

	@Test
	void secondDnWithOptionsIsRejected() throws Exception {
		String ldif = "dn: cn=a,dc=x\ncn: a\ndn;lang-en: cn=b,dc=x\n\n";

		assertThatExceptionOfType(InvalidRecordFormatException.class).isThrownBy(() -> parseOne(ldif))
			.withMessageContaining("exactly one dn");
	}

	@Test
	void dnWithUrlValueIsRejected() throws Exception {
		String ldif = "dn:< https://example.com/dn.txt\ncn: a\n\n";

		assertThatExceptionOfType(InvalidRecordFormatException.class).isThrownBy(() -> parseOne(ldif));
	}

	@Test
	void dnWithoutValueIsRejected() throws Exception {
		String ldif = "dn:\ncn: a\n\n";

		assertThatExceptionOfType(InvalidRecordFormatException.class).isThrownBy(() -> parseOne(ldif));
	}

	@Test
	void eachRecordMayHaveItsOwnDn() throws Exception {
		LdifParser parser = open("dn: cn=a,dc=x\ncn: a\n\ndn: cn=b,dc=x\ncn: b\n\n");

		assertThat(parser.getRecord().getName().toString()).isEqualTo("cn=a,dc=x");
		assertThat(parser.getRecord().getName().toString()).isEqualTo("cn=b,dc=x");
	}

	@Test
	void continuationOfCommentIsNotAppendedToDn() throws Exception {
		LdapAttributes record = parseOne("dn: cn=a,dc=x\n# a comment\n ,ou=admin\ncn: a\n\n");

		assertThat(record.getName().toString()).isEqualTo("cn=a,dc=x");
	}

	@Test
	void continuationOfCommentIsNotAppendedToValue() throws Exception {
		LdapAttributes record = parseOne("dn: cn=a,dc=x\ncn: a\n# a comment\n sn: extra\n\n");

		assertThat(record.get("cn").get()).isEqualTo("a");
		assertThat(record.get("sn")).isNull();
	}

	@Test
	void continuationOfFoldedCommentIsNotAppendedToValue() throws Exception {
		LdapAttributes record = parseOne("dn: cn=a,dc=x\ncn: a\n# a comment\n that is\n folded\n\n");

		assertThat(record.get("cn").get()).isEqualTo("a");
	}

	@Test
	void continuationAfterCommentThenAttributeStillFoldsTheNextAttribute() throws Exception {
		LdapAttributes record = parseOne("dn: cn=a,dc=x\n# a comment\n folded\ncn: a\n b\n\n");

		assertThat(record.get("cn").get()).isEqualTo("ab");
	}

	@Test
	void continuationOfAttributeIsStillAppended() throws Exception {
		LdapAttributes record = parseOne("dn: cn=a,dc=x\ncn: a\n b\n\n");

		assertThat(record.get("cn").get()).isEqualTo("ab");
	}

	@Test
	void dnInUpperCaseStartsARecord() throws Exception {
		LdapAttributes record = parseOne("DN: cn=a,dc=x\ncn: a\n\n");

		assertThat(record).isNotNull();
		assertThat(record.getName().toString()).isEqualTo("cn=a,dc=x");
	}

	@Test
	void changeTypeInOtherCaseIsAChangeRecord() throws Exception {
		LdifParser parser = open("dn: cn=a,dc=x\nChangeType: delete\n\ndn: cn=b,dc=x\ncn: b\n\n");

		assertThat(parser.getRecord()).isNull();
		assertThat(parser.getRecord().getName().toString()).isEqualTo("cn=b,dc=x");
	}

	@Test
	void controlInOtherCaseIsAChangeRecord() throws Exception {
		LdapAttributes record = parseOne("dn: cn=a,dc=x\nControl: 1.2.3\ncn: a\n\n");

		assertThat(record).isNull();
	}

	@Test
	void versionInOtherCaseIsIgnored() throws Exception {
		LdapAttributes record = parseOne("Version: 1\ndn: cn=a,dc=x\ncn: a\n\n");

		assertThat(record.getName().toString()).isEqualTo("cn=a,dc=x");
	}

}

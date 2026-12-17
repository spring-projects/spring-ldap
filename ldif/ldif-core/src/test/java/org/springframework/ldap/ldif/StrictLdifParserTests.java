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

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.URI;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import javax.naming.NamingEnumeration;
import javax.naming.directory.Attribute;

import com.unboundid.ldap.sdk.DN;
import com.unboundid.ldap.sdk.Entry;
import com.unboundid.ldif.LDIFReader;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.ldap.NamingException;
import org.springframework.ldap.core.LdapAttribute;
import org.springframework.ldap.core.LdapAttributes;
import org.springframework.ldap.ldif.parser.Parser;
import org.springframework.ldap.ldif.parser.StrictLdifParser;
import org.springframework.ldap.support.LdapUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/**
 * Tests that {@link StrictLdifParser} reads what RFC 2849 allows, the way the RFC says
 * to, and rejects what it does not allow.
 */
public class StrictLdifParserTests {

	private static StrictLdifParser.Builder builder(byte[] ldif) {
		return StrictLdifParser.withInputStream(new ByteArrayInputStream(ldif));
	}

	private static StrictLdifParser.Builder builder(String ldif) {
		return builder(ldif.getBytes(StandardCharsets.UTF_8));
	}

	private static StrictLdifParser parser(byte[] ldif) {
		return builder(ldif).build();
	}

	private static StrictLdifParser parser(String ldif) {
		return builder(ldif).build();
	}

	private static List<LdapAttributes> parse(String ldif) throws IOException {
		return parse(builder(ldif));
	}

	private static List<LdapAttributes> parse(StrictLdifParser.Builder builder) throws IOException {
		List<LdapAttributes> records = new ArrayList<>();
		try (StrictLdifParser parser = builder.build()) {
			while (parser.hasMoreRecords()) {
				records.add(parser.getRecord());
			}
		}
		return records;
	}

	private static LdapAttributes parseOne(String ldif) throws IOException {
		List<LdapAttributes> records = parse(ldif);
		assertThat(records).hasSize(1);
		return records.get(0);
	}

	private static List<Object> values(LdapAttributes record, String id) throws Exception {
		List<Object> values = new ArrayList<>();
		Attribute attribute = record.get(id);
		assertThat(attribute).as(id).isNotNull();
		NamingEnumeration<?> all = attribute.getAll();
		while (all.hasMore()) {
			values.add(all.next());
		}
		return values;
	}

	// --- what is accepted

	@Test
	void readsRecordsSeparatedByBlankLines() throws Exception {
		List<LdapAttributes> records = parse("dn: cn=a,dc=x\ncn: a\nsn: A\n\n\n\ndn: cn=b,dc=x\ncn: b\n\n");

		assertThat(records).hasSize(2);
		assertThat(records.get(0).getName().toString()).isEqualTo("cn=a,dc=x");
		assertThat(values(records.get(0), "sn")).containsExactly("A");
		assertThat(records.get(1).getName().toString()).isEqualTo("cn=b,dc=x");
	}

	@Test
	void readsAVersionLineOnce() throws Exception {
		assertThat(parse("version: 1\n\ndn: cn=a,dc=x\ncn: a\n")).hasSize(1);
		assertThat(parse("# comment\nVERSION:   1\ndn: cn=a,dc=x\ncn: a\n")).hasSize(1);
		assertThat(parse("dn: cn=a,dc=x\ncn: a\n")).hasSize(1);
	}

	@Test
	void readsCrLfAndLfAndAFinalLineWithoutTerminator() throws Exception {
		List<LdapAttributes> records = parse("dn: cn=a,dc=x\r\ncn: a\r\n\r\ndn: cn=b,dc=x\ncn: b");

		assertThat(records).hasSize(2);
		assertThat(values(records.get(0), "cn")).containsExactly("a");
		assertThat(values(records.get(1), "cn")).containsExactly("b");
	}

	@Test
	void joinsFoldedLines() throws Exception {
		LdapAttributes record = parseOne("dn: cn=a,\n dc=x\ncn: abc\n def\n  ghi\n\n");

		assertThat(record.getName().toString()).isEqualTo("cn=a,dc=x");
		assertThat(values(record, "cn")).containsExactly("abcdef ghi");
	}

	@Test
	void skipsCommentsAndWhatContinuesThem() throws Exception {
		LdapAttributes record = parseOne(
				"# first\n dn: not a dn\ndn: cn=a,dc=x\n# one\n sn: two\ncn: a\n b\n# last\n\n");

		assertThat(record.getName().toString()).isEqualTo("cn=a,dc=x");
		assertThat(values(record, "cn")).containsExactly("ab");
		assertThat(record.get("sn")).isNull();
	}

	@Test
	void readsBase64ValuesAndDn() throws Exception {
		String dn = Base64.getEncoder().encodeToString("cn=Jörg,dc=x".getBytes(StandardCharsets.UTF_8));
		String value = Base64.getEncoder().encodeToString(new byte[] { 0, 1, 2, (byte) 0xFF });
		LdapAttributes record = parseOne("dn:: " + dn + "\njpegPhoto::   " + value + "\nempty::\n\n");

		assertThat(record.getName().toString()).isEqualTo("cn=Jörg,dc=x");
		assertThat((byte[]) values(record, "jpegPhoto").get(0)).containsExactly(0, 1, 2, (byte) 0xFF);
		assertThat((byte[]) values(record, "empty").get(0)).isEmpty();
	}

	@Test
	void readsUrlValuesWithoutFetchingThem() throws Exception {
		LdapAttributes record = parseOne("dn: cn=a,dc=x\njpegPhoto:< file:///does/not/exist.jpg\n\n");

		assertThat(values(record, "jpegPhoto")).containsExactly(URI.create("file:///does/not/exist.jpg"));
	}

	@Test
	void readsOptionsAndObjectIdentifiers() throws Exception {
		LdapAttributes record = parseOne("dn: cn=a,dc=x\ncn;lang-en;x-note: a\n2.5.4.3: b\n\n");

		assertThat(((LdapAttribute) record.get("cn")).getOptions()).containsExactlyInAnyOrder("lang-en", "x-note");
		assertThat(values(record, "2.5.4.3")).containsExactly("b");
	}

	@Test
	void collectsTheValuesOfAnAttributeWhateverItsOptions() throws Exception {
		LdapAttributes record = parseOne(
				"dn: cn=a,dc=x\ncn: a\ncn;lang-en: b\nCN;LANG-EN: c\nou;lang-ja: d\nou: e\n\n");

		assertThat(values(record, "cn")).containsExactly("a", "b", "c");
		assertThat(((LdapAttribute) record.get("cn")).getOptions()).isEmpty();
		assertThat(values(record, "ou")).containsExactly("d", "e");
		assertThat(((LdapAttribute) record.get("ou")).getOptions()).containsExactly("lang-ja");
		assertThat(record.toString()).contains("cn: b").contains("ou: e");
	}

	@Test
	void dropsSpacesBeforeTheValueAndKeepsThoseInsideIt() throws Exception {
		LdapAttributes record = parseOne("dn: cn=a,dc=x\ncn:     a  b\nsn:\n\n");

		assertThat(values(record, "cn")).containsExactly("a  b");
		assertThat(values(record, "sn")).containsExactly("");
	}

	@Test
	void readsNonAsciiValuesAsUtf8() throws Exception {
		LdapAttributes record = parseOne("dn: cn=J\u00f6rg,dc=x\ncn: J\u00f6rg-M\u00fcller (\u65e5\u672c)\n\n");

		assertThat(record.getName().toString()).isEqualTo("cn=J\u00f6rg,dc=x");
		assertThat(values(record, "cn")).containsExactly("J\u00f6rg-M\u00fcller (\u65e5\u672c)");
	}

	@Test
	@SuppressWarnings("deprecation")
	void readsWhatLdapAttributesWritesForNonAsciiValues() throws Exception {
		LdapAttributes written = new LdapAttributes();
		written.setName(LdapUtils.newLdapName("cn=J\u00f6rg,dc=x"));
		written.put(new LdapAttribute("cn", "J\u00f6rg"));
		written.put(new LdapAttribute("description", "\u65e5\u672c, with: punctuation"));

		LdapAttributes read = parseOne(written.toString() + "\n");

		assertThat(read.getName()).isEqualTo(written.getName());
		assertThat(values(read, "cn")).containsExactly("J\u00f6rg");
		assertThat(values(read, "description")).containsExactly("\u65e5\u672c, with: punctuation");
	}

	@Test
	void readsATabInAValue() throws Exception {
		LdapAttributes record = parseOne("dn: cn=a,dc=x\ncn: a\tb\n\n");

		assertThat(values(record, "cn")).containsExactly("a\tb");
	}

	@Test
	void rejectsNonAsciiValuesThatAreNotEncodedWhenBase64IsRequiredForThem() {
		assertThatExceptionOfType(InvalidAttributeFormatException.class)
			.isThrownBy(() -> parse(builder("dn: cn=a,dc=x\ncn: J\u00f6rg\n").requireBase64ForNonAscii(true)))
			.withMessageStartingWith("Line 2: ")
			.withMessageContaining("not ASCII");
		assertThatExceptionOfType(InvalidAttributeFormatException.class)
			.isThrownBy(() -> parse(builder("dn: cn=J\u00f6rg,dc=x\ncn: a\n").requireBase64ForNonAscii(true)))
			.withMessageStartingWith("Line 1: ");
	}

	@Test
	void readsNonAsciiValuesThatAreEncodedWhenBase64IsRequiredForThem() throws Exception {
		String value = Base64.getEncoder().encodeToString("J\u00f6rg".getBytes(StandardCharsets.UTF_8));

		LdapAttributes record = parse(builder("dn: cn=a,dc=x\ncn:: " + value + "\n").requireBase64ForNonAscii(true))
			.get(0);

		assertThat(new String((byte[]) values(record, "cn").get(0), StandardCharsets.UTF_8)).isEqualTo("J\u00f6rg");
	}

	@ParameterizedTest(name = "{0}")
	@MethodSource("lineBreaks")
	void rejectsCharactersThatSomeReadersTreatAsLineBreaksWhateverIsRequiredForNonAscii(String name, char c) {
		String ldif = "dn: cn=a,dc=x\ncn: a" + c + "dn: cn=evil,dc=x\n";
		String dn = "dn: cn=a" + c + "b,dc=x\ncn: a\n";

		for (boolean require : new boolean[] { true, false }) {
			assertThatExceptionOfType(InvalidAttributeFormatException.class)
				.isThrownBy(() -> parse(builder(ldif).requireBase64ForNonAscii(require)))
				.withMessageStartingWith("Line 2: ");
			assertThatExceptionOfType(InvalidAttributeFormatException.class)
				.isThrownBy(() -> parse(builder(dn).requireBase64ForNonAscii(require)))
				.withMessageStartingWith("Line 1: ");
		}
	}

	static Stream<Arguments> lineBreaks() {
		return Stream.of(Arguments.of("NUL", '\u0000'), Arguments.of("SOH", '\u0001'),
				Arguments.of("vertical tab", '\u000B'), Arguments.of("form feed", '\u000C'),
				Arguments.of("file separator", '\u001C'), Arguments.of("group separator", '\u001D'),
				Arguments.of("record separator", '\u001E'), Arguments.of("unit separator", '\u001F'),
				Arguments.of("next line", '\u0085'), Arguments.of("line separator", '\u2028'),
				Arguments.of("paragraph separator", '\u2029'));
	}

	@Test
	void readsCharactersThatSomeReadersTreatAsLineBreaksWhenTheyAreEncoded() throws Exception {
		String value = Base64.getEncoder().encodeToString("a\u2028b\u000Bc".getBytes(StandardCharsets.UTF_8));

		LdapAttributes record = parseOne("dn: cn=a,dc=x\ncn:: " + value + "\n");

		assertThat(new String((byte[]) values(record, "cn").get(0), StandardCharsets.UTF_8))
			.isEqualTo("a\u2028b\u000Bc");
	}

	@Test
	void collectsValuesOfAnAttributeAndKeepsEachOnce() throws Exception {
		LdapAttributes record = parseOne("dn: cn=a,dc=x\nmember: u1\nmember: u2\nMEMBER: u1\n\n");

		assertThat(values(record, "member")).containsExactly("u1", "u2");
	}

	@Test
	void attributeIdsAreCaseSensitiveWhenAskedTo() throws Exception {
		StrictLdifParser parser = builder("dn: cn=a,dc=x\ncn: a\n").caseSensitive(true).build();

		LdapAttributes record = parser.getRecord();

		assertThat(record.get("cn")).isNotNull();
		assertThat(record.get("CN")).isNull();
	}

	@Test
	void readsAnEmptyDn() throws Exception {
		LdapAttributes record = parseOne("dn:\nobjectClass: top\n\n");

		assertThat(record.getName().isEmpty()).isTrue();
	}

	@Test
	void hasMoreRecordsIsFalseWhenOnlyBlankLinesAndCommentsAreLeft() throws Exception {
		StrictLdifParser parser = parser("dn: cn=a,dc=x\ncn: a\n\n# a comment\n\n\n");

		assertThat(parser.hasMoreRecords()).isTrue();
		assertThat(parser.getRecord()).isNotNull();
		assertThat(parser.hasMoreRecords()).isFalse();
		assertThat(parser.getRecord()).isNull();
	}

	@Test
	void anEmptyResourceHasNoRecords() throws Exception {
		assertThat(parse("")).isEmpty();
		assertThat(parse("\n\n# only a comment\n")).isEmpty();
	}

	@Test
	void resetIsUnsupported() {
		assertThatExceptionOfType(UnsupportedOperationException.class)
			.isThrownBy(() -> parser("dn: cn=a,dc=x\ncn: a\n").reset());
	}

	@Test
	void doesNotNeedToBeOpenedOrConfiguredAfterItIsBuilt() throws Exception {
		StrictLdifParser parser = parser("dn: cn=a,dc=x\ncn: a\n");

		parser.open();

		assertThat(parser.isReady()).isTrue();
		assertThat(parser.getRecord()).isNotNull();
		assertThatExceptionOfType(UnsupportedOperationException.class)
			.isThrownBy(() -> parser.setResource(new ByteArrayResource(new byte[0])));
		assertThatExceptionOfType(UnsupportedOperationException.class)
			.isThrownBy(() -> parser.setCaseInsensitive(false));
	}

	@Test
	void appliesTheRecordValidator() throws Exception {
		StrictLdifParser parser = builder("dn: cn=a,dc=x\ncn: a\n\ndn: cn=b,dc=x\nobjectClass: top\n")
			.recordValidator((record) -> record.get("objectClass") != null)
			.build();

		assertThatExceptionOfType(InvalidRecordFormatException.class).isThrownBy(parser::getRecord)
			.withMessageStartingWith("Line 1: ")
			.withMessageContaining("is not valid");
	}

	@Test
	void readsRecordsThatPassTheRecordValidator() throws Exception {
		List<LdapAttributes> records = parse(builder("dn: cn=a,dc=x\nobjectClass: top\n")
			.recordValidator((record) -> record.get("objectClass") != null));

		assertThat(records).hasSize(1);
	}

	private static String rfc2849Examples() throws IOException {
		return new String(new ClassPathResource("test.ldif").getInputStream().readAllBytes(), StandardCharsets.UTF_8);
	}

	@Test
	void readsTheValidContentExamplesOfRfc2849() throws Exception {
		String all = rfc2849Examples();
		String content = all.substring(0, all.indexOf("dn: cn=Harry Jacobs"))
				+ all.substring(all.indexOf("dn: cn=Horatio Jensen"), all.indexOf("dn: cn=Fiona Jensen"));

		List<LdapAttributes> records = parse(content);

		assertThat(records).hasSize(7);
		assertThat(records).allSatisfy((record) -> assertThat(record.get("objectclass")).isNotNull());
	}

	@Test
	void rejectsTheInvalidAttributeOfExample5() throws Exception {
		assertThatExceptionOfType(InvalidAttributeFormatException.class).isThrownBy(() -> parse(rfc2849Examples()))
			.withMessageStartingWith("Line 138: ");
	}

	@Test
	void rejectsTheChangeRecordsOfRfc2849InsteadOfIgnoringThem() throws Exception {
		String all = rfc2849Examples();
		String withoutExample5 = all.substring(0, all.indexOf("dn: cn=Harry Jacobs"))
				+ all.substring(all.indexOf("dn: cn=Horatio Jensen"));

		assertThatExceptionOfType(InvalidRecordFormatException.class).isThrownBy(() -> parse(withoutExample5))
			.withMessageContaining("change record");
	}

	@Test
	void rejectsATextFileThatIsNotLdif() {
		assertThatExceptionOfType(InvalidRecordFormatException.class)
			.isThrownBy(() -> parse("This is just some random text"))
			.withMessageContaining("must start with a dn");
	}

	@Test
	void builderRejectsValuesThatCannotWork() {
		assertThatExceptionOfType(IllegalArgumentException.class)
			.isThrownBy(() -> StrictLdifParser.withInputStream(null));
		assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> builder("").maxAttributeLength(0));
		assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> builder("").maxRecordLength(-1));
		assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> builder("").recordValidator(null));
	}

	@Test
	void closesTheStreamItReadsAndMayBeClosedAgain() throws Exception {
		AtomicBoolean closed = new AtomicBoolean();
		InputStream inputStream = new ByteArrayInputStream("dn: cn=a,dc=x\ncn: a\n".getBytes()) {
			@Override
			public void close() throws IOException {
				closed.set(true);
				super.close();
			}
		};
		try (StrictLdifParser parser = StrictLdifParser.withInputStream(inputStream).build()) {
			assertThat(parser.getRecord()).isNotNull();
			assertThat(closed).isFalse();
		}

		assertThat(closed).isTrue();
	}

	@Test
	void readsWithoutCheckedExceptions() {
		List<String> names = new ArrayList<>();
		try (StrictLdifParser parser = parser("dn: cn=a,dc=x\ncn: a\n\n# c\n\ndn: cn=b,dc=x\ncn: b\n\n")) {
			for (LdapAttributes record : parser) {
				names.add(record.getName().toString());
			}
		}

		assertThat(names).containsExactly("cn=a,dc=x", "cn=b,dc=x");
	}

	@Test
	void streamsTheRecords() {
		try (StrictLdifParser parser = parser("dn: cn=a,dc=x\ncn: a\n\ndn: cn=b,dc=x\ncn: b\n\n")) {
			List<String> names = StreamSupport.stream(parser.spliterator(), false)
				.map((record) -> record.getName().toString())
				.toList();

			assertThat(names).containsExactly("cn=a,dc=x", "cn=b,dc=x");
		}
	}

	@Test
	void iteratorReadsOnlyWhatIsConsumed() {
		StrictLdifParser parser = parser("dn: cn=a,dc=x\ncn: a\n\ndn: cn=b,dc=x\ncn: b\n\nnot a dn\n");

		Iterator<LdapAttributes> records = parser.iterator();

		assertThat(records.hasNext()).isTrue();
		assertThat(records.next().getName().toString()).isEqualTo("cn=a,dc=x");
	}

	@Test
	void iteratorReadsTheRecordsThatAreLeft() {
		StrictLdifParser parser = parser("dn: cn=a,dc=x\ncn: a\n\ndn: cn=b,dc=x\ncn: b\n");
		parser.getRecord();

		List<String> names = new ArrayList<>();
		parser.forEach((record) -> names.add(record.getName().toString()));

		assertThat(names).containsExactly("cn=b,dc=x");
	}

	@Test
	void iteratorThrowsWhatTheParserThrows() {
		StrictLdifParser parser = parser("dn: cn=a,dc=x\ncn: a\n\nnot a dn\n");

		assertThatExceptionOfType(InvalidRecordFormatException.class).isThrownBy(() -> {
			for (LdapAttributes record : parser) {
				assertThat(record).isNotNull();
			}
		}).withMessageStartingWith("Line 4: ");
	}

	@Test
	void nextThrowsWhenThereAreNoMoreRecords() {
		Iterator<LdapAttributes> records = parser("dn: cn=a,dc=x\ncn: a\n").iterator();
		records.next();

		assertThat(records.hasNext()).isFalse();
		assertThatExceptionOfType(NoSuchElementException.class).isThrownBy(records::next);
	}

	@Test
	void throwsAnUncheckedIoExceptionForAnIoException() {
		InputStream failing = new InputStream() {
			@Override
			public int read() throws IOException {
				throw new IOException("broken");
			}
		};
		StrictLdifParser parser = StrictLdifParser.withInputStream(failing).build();

		assertThatExceptionOfType(UncheckedIOException.class).isThrownBy(parser::hasMoreRecords)
			.withCauseInstanceOf(IOException.class);
		assertThatExceptionOfType(UncheckedIOException.class).isThrownBy(parser::getRecord);
		assertThatExceptionOfType(UncheckedIOException.class).isThrownBy(() -> parser.forEach((record) -> {
		}));
	}

	@Test
	void canBeUsedWhereAParserIs() throws Exception {
		Parser parser = parser("dn: cn=a,dc=x\ncn: a\n");
		try {
			assertThat(parser.hasMoreRecords()).isTrue();
			assertThat(parser.getRecord()).isInstanceOf(LdapAttributes.class);
			assertThat(parser.hasMoreRecords()).isFalse();
		}
		finally {
			parser.close();
		}
	}

	// --- what is rejected

	static Stream<Arguments> rejected() {
		String tooManyAttributeBytes = "dn: cn=a,dc=x\ncn: " + "a".repeat(100) + "\n";
		return Stream.of(Arguments.of("a second dn", "dn: cn=a,dc=x\ncn: a\ndn: cn=b,dc=x\n"),
				Arguments.of("a second dn in other case", "dn: cn=a,dc=x\ncn: a\nDN: cn=b,dc=x\n"),
				Arguments.of("a second dn with options", "dn: cn=a,dc=x\ncn: a\ndn;lang-en: cn=b,dc=x\n"),
				Arguments.of("two records with no blank line between them",
						"dn: cn=a,dc=x\ncn: a\ndn: cn=b,dc=x\ncn: b\n"),
				Arguments.of("attributes before the dn", "cn: junk\ndn: cn=a,dc=x\ncn: a\n"),
				Arguments.of("a record with no dn", "cn: a\nsn: b\n"),
				Arguments.of("a record with no attributes", "dn: cn=a,dc=x\n\n"),
				Arguments.of("a change record", "dn: cn=a,dc=x\nchangetype: delete\n"),
				Arguments.of("a change record in other case", "dn: cn=a,dc=x\nChangeType: delete\n"),
				Arguments.of("a control", "dn: cn=a,dc=x\ncontrol: 1.2.3\ncn: a\n"),
				Arguments.of("a version other than 1", "version: 2\ndn: cn=a,dc=x\ncn: a\n"),
				Arguments.of("a version that is not first",
						"dn: cn=a,dc=x\ncn: a\n\nversion: 1\ndn: cn=b,dc=x\ncn: b\n"),
				Arguments.of("a lone CR", "dn: cn=a,dc=x\ncn: a\rsn: b\n"),
				Arguments.of("a CR at the end of the resource", "dn: cn=a,dc=x\ncn: a\r"),
				Arguments.of("a byte order mark", "﻿dn: cn=a,dc=x\ncn: a\n"),
				Arguments.of("a continuation with nothing to continue", " cn: a\ndn: cn=a,dc=x\ncn: a\n"),
				Arguments.of("a dn with a URL", "dn:< https://example.com/dn.txt\ncn: a\n"),
				Arguments.of("a dn that is not a name", "dn: not a name\ncn: a\n"),
				Arguments.of("a dn that is not base-64", "dn:: ***\ncn: a\n"),
				Arguments.of("a dn that is not UTF-8", "dn:: Y249/w==\ncn: a\n"),
				Arguments.of("a line without a colon", "dn: cn=a,dc=x\nnotanattribute\n"),
				Arguments.of("a description that starts with a hyphen", "dn: cn=a,dc=x\n-cn: a\n"),
				Arguments.of("a description that starts with a digit and is not an OID", "dn: cn=a,dc=x\n1abc: a\n"),
				Arguments.of("an OID with an empty part", "dn: cn=a,dc=x\n2..5: a\n"),
				Arguments.of("an empty option", "dn: cn=a,dc=x\ncn;: a\n"),
				Arguments.of("an option with a bad character", "dn: cn=a,dc=x\ncn;lang_en: a\n"),
				Arguments.of("a space in a description", "dn: cn=a,dc=x\nc n: a\n"),
				Arguments.of("NUL in a value", "dn: cn=a,dc=x\ncn: a\u0000b\n"),
				Arguments.of("base-64 that is not padded", "dn: cn=a,dc=x\ncn:: YQ\n"),
				Arguments.of("a value that ends with a space", "dn: cn=a,dc=x\ncn: a \n"),
				Arguments.of("a dn that ends with a space", "dn: cn=a,dc=x \ncn: a\n"),
				Arguments.of("a value that starts with a colon", "dn: cn=a,dc=x\ncn: :a\n"),
				Arguments.of("a value that starts with a less-than sign", "dn: cn=a,dc=x\ncn: <a\n"),
				Arguments.of("a value that is not base-64", "dn: cn=a,dc=x\ncn:: a b\n"),
				Arguments.of("a URL without a scheme", "dn: cn=a,dc=x\njpegPhoto:< /path/only\n"),
				Arguments.of("a URL that is not one", "dn: cn=a,dc=x\njpegPhoto:< http://[bad\n"),
				Arguments.of("an attribute that is not a dn but looks like one", "dn: cn=a,dc=x\ndn:: Y249Yg==\n"));
	}

	@ParameterizedTest(name = "{0}")
	@MethodSource("rejected")
	void rejectsWithAnExceptionThatNamesTheLine(String name, String ldif) {
		assertThatExceptionOfType(NamingException.class).isThrownBy(() -> parse(ldif))
			.satisfies((ex) -> assertThat(ex).isInstanceOfAny(InvalidRecordFormatException.class,
					InvalidAttributeFormatException.class))
			.withMessageStartingWith("Line ");
	}

	@Test
	void rejectsALineThatIsNotUtf8() {
		byte[] ldif = new byte[] { 'd', 'n', ':', ' ', 'c', 'n', '=', (byte) 0xC3, (byte) 0x28, '\n', 'c', 'n', ':',
				' ', 'a', '\n' };

		assertThatExceptionOfType(UncheckedIOException.class).isThrownBy(() -> parser(ldif).getRecord())
			.withCauseInstanceOf(CharacterCodingException.class);
	}

	@Test
	void namesTheLineOfTheProblem() {
		assertThatExceptionOfType(NamingException.class)
			.isThrownBy(() -> parse("dn: cn=a,dc=x\ncn: a\n\ndn: cn=b,dc=x\ncn: b\nbad line\n"))
			.withMessageStartingWith("Line 6: ");
	}

	@Test
	void doesNotRepeatAValueInTheMessage() {
		assertThatExceptionOfType(NamingException.class)
			.isThrownBy(() -> parse("dn: cn=a,dc=x\ncn:: top-secret-value!\n"))
			.withMessageNotContaining("secret");
	}

	@Test
	void rejectsAnAttributeLongerThanTheMaximum() throws Exception {
		StrictLdifParser parser = builder("dn: cn=a,dc=x\ncn: " + "a".repeat(100) + "\n").maxAttributeLength(50)
			.build();

		assertThatExceptionOfType(InvalidRecordFormatException.class).isThrownBy(parser::getRecord)
			.withMessageContaining("longer than the maximum of 50");
	}

	@Test
	void rejectsFoldedLinesThatTogetherAreLongerThanTheMaximum() throws Exception {
		StrictLdifParser parser = builder("dn: cn=a,dc=x\ncn: aaaaaaaaaa\n aaaaaaaaaa\n aaaaaaaaaa\n aaaaaaaaaa\n")
			.maxAttributeLength(30)
			.build();

		assertThatExceptionOfType(InvalidRecordFormatException.class).isThrownBy(parser::getRecord);
	}

	@Test
	void rejectsARecordLongerThanTheMaximum() throws Exception {
		StrictLdifParser parser = builder("dn: cn=a,dc=x\ncn: aaaaaaaaaa\nsn: bbbbbbbbbb\nuid: cccccccccc\n")
			.maxRecordLength(40)
			.build();

		assertThatExceptionOfType(InvalidRecordFormatException.class).isThrownBy(parser::getRecord)
			.withMessageContaining("longer than the maximum of 40");
	}

	@Test
	void readsAHugeNumberOfValuesInLinearTime() throws Exception {
		StringBuilder ldif = new StringBuilder("dn: cn=a,dc=x\n");
		for (int i = 0; i < 300_000; i++) {
			ldif.append("member: user").append(i).append('\n');
		}

		long start = System.nanoTime();
		LdapAttributes record = parseOne(ldif.toString());

		assertThat(record.get("member").size()).isEqualTo(300_000);
		assertThat((System.nanoTime() - start) / 1_000_000).isLessThan(10_000);
	}

	// --- agrees with another reader on what valid LDIF means

	static Stream<String> valid() {
		return Stream.of("dn: cn=a,dc=x\ncn: a\nsn: A\nobjectClass: top\nobjectClass: person\n",
				"version: 1\n\ndn: cn=a,dc=x\ncn: a\n# comment\n sn: ignored\ndescription: one\n two\n",
				"dn: cn=a\\, b,dc=x\ncn: a, b\n",
				"dn:: " + Base64.getEncoder().encodeToString("cn=Jörg,dc=x".getBytes(StandardCharsets.UTF_8))
						+ "\ncn:: " + Base64.getEncoder().encodeToString("Jörg".getBytes(StandardCharsets.UTF_8))
						+ "\n",
				"dn: cn=a,dc=x\r\ncn: a\r\ndescription:   padded\r\n", "dn: cn=a,dc=x\ncn;lang-en: a\nsn;lang-de: b\n");
	}

	@ParameterizedTest
	@MethodSource("valid")
	void readsValidLdifAsUnboundIdDoes(String ldif) throws Exception {
		Entry expected;
		try (LDIFReader reader = new LDIFReader(new ByteArrayInputStream(ldif.getBytes(StandardCharsets.UTF_8)))) {
			expected = reader.readEntry();
		}
		LdapAttributes actual = parseOne(ldif);

		assertThat(new DN(actual.getName().toString())).isEqualTo(new DN(expected.getDN()));
		Set<String> expectedValues = new TreeSet<>();
		expected.getAttributes().forEach((attribute) -> {
			for (String value : attribute.getValues()) {
				expectedValues.add(attribute.getBaseName().toLowerCase(Locale.ROOT) + "=" + value);
			}
		});
		Set<String> actualValues = new TreeSet<>();
		NamingEnumeration<? extends Attribute> all = actual.getAll();
		while (all.hasMore()) {
			Attribute attribute = all.next();
			NamingEnumeration<?> each = attribute.getAll();
			while (each.hasMore()) {
				Object value = each.next();
				actualValues.add(attribute.getID().toLowerCase(Locale.ROOT) + "="
						+ ((value instanceof byte[] bytes) ? new String(bytes, StandardCharsets.UTF_8) : value));
			}
		}
		assertThat(actualValues).isEqualTo(expectedValues);
	}

}

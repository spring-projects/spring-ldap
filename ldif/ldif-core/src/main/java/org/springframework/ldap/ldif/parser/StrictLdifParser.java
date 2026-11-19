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

package org.springframework.ldap.ldif.parser;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.function.Predicate;

import javax.naming.directory.Attribute;

import org.springframework.core.io.Resource;
import org.springframework.ldap.core.LdapAttribute;
import org.springframework.ldap.core.LdapAttributes;
import org.springframework.ldap.ldif.InvalidAttributeFormatException;
import org.springframework.ldap.ldif.InvalidRecordFormatException;
import org.springframework.ldap.support.LdapUtils;
import org.springframework.util.Assert;

/**
 * A {@link Parser} that reads LDIF the way RFC 2849 defines it. It throws an
 * {@link InvalidRecordFormatException} or an {@link InvalidAttributeFormatException},
 * which name the line, for input that the RFC does not allow.
 * <p>
 * "Strict" means that it never repairs, skips or guesses: input that has more than one
 * reading is rejected, where a more lenient reader would pick one. It does not mean that
 * it implements the whole grammar of the RFC, and the places where it differs from the
 * RFC are listed below.
 * <p>
 * A parser reads the {@link InputStream} that it is given, as UTF-8, and it is immutable
 * apart from how far it has read. Create one with {@link #withInputStream(InputStream)},
 * and close it to close the stream. It is {@link Iterable}, so that its records can be
 * read with a {@code for} loop:
 *
 * <pre class="code">
 * try (StrictLdifParser parser = StrictLdifParser.withInputStream(inputStream).build()) {
 * 	for (LdapAttributes record : parser) {
 * 		// ...
 * 	}
 * }
 * </pre>
 *
 * It can be iterated once: an iterator reads the records that are left. A stream of them
 * is {@code StreamSupport.stream(parser.spliterator(), false)}.
 * <p>
 * None of its methods throws a checked exception, so an {@link IOException} is thrown as
 * an {@link UncheckedIOException}. It does not read change records, and it rejects them.
 * <p>
 * It is a {@link Parser} so that code that uses one can use it, but it is ready to read
 * as soon as it is built: {@link #open()} does nothing, and
 * {@link #setResource(Resource)}, {@link #setCaseInsensitive(boolean)} and
 * {@link #reset()} are not supported.
 *
 * <h2>Where it deviates from RFC 2849</h2> It is stricter than the RFC in these ways:
 * <ul>
 * <li>A value that is not base-64 encoded cannot end with a space, which readers disagree
 * about keeping.</li>
 * <li>A value that is not base-64 encoded cannot have a control character other than a
 * tab, or U+0085, U+2028 or U+2029. Some readers treat them as line breaks, though the
 * RFC allows the control characters.</li>
 * <li>The length of an attribute and of a record is limited, see
 * {@link Builder#maxAttributeLength(int)} and {@link Builder#maxRecordLength(int)}, which
 * the RFC does not do.</li>
 * </ul>
 * It is more lenient than the RFC in these ways:
 * <ul>
 * <li>A {@code version: 1} line, which the RFC requires, is optional.</li>
 * <li>A value that is not base-64 encoded can have characters that are not ASCII, as
 * UTF-8, unless {@link Builder#requireBase64ForNonAscii(boolean)} is {@code true}.</li>
 * <li>A numeric object identifier can have any number of dots, where the grammar of the
 * RFC has one, and a URL can be any absolute URI.</li>
 * </ul>
 * It does not keep everything that it reads, because of what an {@link LdapAttributes}
 * can represent:
 * <ul>
 * <li>A value that an attribute has more than once is kept once.</li>
 * <li>The values of attributes that have the same name are collected in one attribute,
 * whatever their options, and the attribute has the options of the first of them. For
 * example, {@code cn} and {@code cn;lang-en} are one attribute, as they are not in
 * LDAP.</li>
 * </ul>
 *
 * @author Josh Cummings
 * @since 4.0.8
 */
public final class StrictLdifParser implements Parser, Iterable<LdapAttributes>, AutoCloseable {

	/**
	 * The default for {@link Builder#maxAttributeLength(int)}.
	 */
	public static final int DEFAULT_MAX_ATTRIBUTE_LENGTH = 16 * 1024 * 1024;

	/**
	 * The default for {@link Builder#maxRecordLength(int)}.
	 */
	public static final int DEFAULT_MAX_RECORD_LENGTH = 128 * 1024 * 1024;

	private static final String DN = "dn";

	private static final String VERSION = "version";

	private static final char BYTE_ORDER_MARK = '﻿';

	private static final char LAST_ASCII = '\u007F';

	private final Reader reader;

	private final boolean caseInsensitive;

	private final int maxAttributeLength;

	private final int maxRecordLength;

	private final boolean requireBase64ForNonAscii;

	private final Predicate<LdapAttributes> recordValidator;

	private final char[] buffer = new char[8192];

	private int position;

	private int limit;

	/**
	 * The number of the line most recently read.
	 */
	private int lineNumber;

	/**
	 * The number of the line that the logical line most recently returned started on.
	 */
	private int logicalLineNumber;

	/**
	 * A line that has been read to find out whether it continues the one before it.
	 */
	private String pendingLine;

	/**
	 * The first line of the next record, once {@link #hasMoreRecords()} has had to read
	 * it.
	 */
	private String peekedLine;

	private boolean versionAllowed = true;

	private StrictLdifParser(Builder builder) {
		this.reader = new InputStreamReader(builder.inputStream, utf8Decoder());
		this.caseInsensitive = !builder.caseSensitive;
		this.maxAttributeLength = builder.maxAttributeLength;
		this.maxRecordLength = builder.maxRecordLength;
		this.requireBase64ForNonAscii = builder.requireBase64ForNonAscii;
		this.recordValidator = builder.recordValidator;
	}

	/**
	 * Starts building a parser that reads the stream. Closing the parser closes the
	 * stream.
	 * @param inputStream the stream to read, which holds LDIF encoded as UTF-8
	 * @return a {@link Builder} that has the defaults of the options
	 */
	public static Builder withInputStream(InputStream inputStream) {
		return new Builder(inputStream);
	}

	/**
	 * A decoder is not thread safe, so each parser has its own, and it reports input that
	 * is not UTF-8 instead of replacing it.
	 */
	private static CharsetDecoder utf8Decoder() {
		return StandardCharsets.UTF_8.newDecoder()
			.onMalformedInput(CodingErrorAction.REPORT)
			.onUnmappableCharacter(CodingErrorAction.REPORT);
	}

	/**
	 * Closes the stream that the parser reads. This has no effect once it is closed.
	 * @throws UncheckedIOException if the stream cannot be closed
	 */
	@Override
	public void close() {
		try {
			this.reader.close();
		}
		catch (IOException ex) {
			throw new UncheckedIOException(ex);
		}
	}

	/**
	 * Whether there is another record to read. It reads ahead until it finds the first
	 * line of one, so it returns {@code false} when only blank lines and comments are
	 * left.
	 * @return whether {@link #getRecord()} returns a record
	 * @throws UncheckedIOException if the stream cannot be read
	 */
	@Override
	public boolean hasMoreRecords() {
		try {
			if (this.peekedLine == null) {
				this.peekedLine = nextContentLine();
			}
			return this.peekedLine != null;
		}
		catch (IOException ex) {
			throw new UncheckedIOException(ex);
		}
	}

	/**
	 * Reads the next record.
	 * @return the record, or {@code null} if there are no more
	 * @throws UncheckedIOException if the stream cannot be read
	 * @throws InvalidRecordFormatException if the record is not one that RFC 2849 allows,
	 * or does not satisfy the {@link Builder#recordValidator(Predicate)}
	 * @throws InvalidAttributeFormatException if one of its attributes is not
	 */
	@Override
	public LdapAttributes getRecord() {
		try {
			return readRecord();
		}
		catch (IOException ex) {
			throw new UncheckedIOException(ex);
		}
	}

	/**
	 * Iterates over the records that are left to read, one at a time as it is used. The
	 * iterator throws what {@link #getRecord()} throws, and a
	 * {@link NoSuchElementException} when there are no more records.
	 * @return an iterator over the records that are left
	 */
	@Override
	public Iterator<LdapAttributes> iterator() {
		return new Iterator<>() {
			@Override
			public boolean hasNext() {
				return hasMoreRecords();
			}

			@Override
			public LdapAttributes next() {
				LdapAttributes record = getRecord();
				if (record == null) {
					throw new NoSuchElementException();
				}
				return record;
			}
		};
	}

	/**
	 * Not supported: a parser reads the stream that it is built with.
	 * @param resource ignored
	 * @throws UnsupportedOperationException always
	 */
	@Override
	public void setResource(Resource resource) {
		throw new UnsupportedOperationException("A StrictLdifParser reads the InputStream that it is built with");
	}

	/**
	 * Not supported: use {@link Builder#caseSensitive(boolean)}.
	 * @param caseInsensitive ignored
	 * @throws UnsupportedOperationException always
	 */
	@Override
	public void setCaseInsensitive(boolean caseInsensitive) {
		throw new UnsupportedOperationException("Use Builder#caseSensitive to configure a StrictLdifParser");
	}

	/**
	 * Does nothing: a parser is ready to read as soon as it is built.
	 */
	@Override
	public void open() {
	}

	/**
	 * Not supported: a stream cannot be read again.
	 * @throws UnsupportedOperationException always
	 */
	@Override
	public void reset() {
		throw new UnsupportedOperationException("A StrictLdifParser cannot read its InputStream again");
	}

	/**
	 * Whether the parser is ready to read, which it is as soon as it is built.
	 * @return {@code true}
	 */
	@Override
	public boolean isReady() {
		return true;
	}

	private LdapAttributes readRecord() throws IOException {
		String dnLine = this.peekedLine;
		this.peekedLine = null;
		if (dnLine == null) {
			dnLine = nextContentLine();
		}
		if (dnLine == null) {
			return null;
		}
		LdapAttributes record = new LdapAttributes(this.caseInsensitive);
		int recordStart = this.logicalLineNumber;
		long recordLength = dnLine.length();
		readDn(dnLine, record);
		String line;
		while ((line = readLogicalLine()) != null && !line.isEmpty()) {
			recordLength += line.length();
			if (recordLength > this.maxRecordLength) {
				throw recordError("The record is longer than the maximum of " + this.maxRecordLength + " characters");
			}
			readAttribute(line, record);
		}
		if (record.size() == 0) {
			throw recordError("The record that starts on line " + recordStart + " has no attributes", recordStart);
		}
		if (!this.recordValidator.test(record)) {
			throw recordError("The record that starts on line " + recordStart + " is not valid", recordStart);
		}
		return record;
	}

	/**
	 * Returns the next line that is not blank and not a comment, once the version line
	 * has been checked, or {@code null} if there is none.
	 */
	private String nextContentLine() throws IOException {
		while (true) {
			String line = readLogicalLine();
			if (line == null) {
				return null;
			}
			if (line.isEmpty()) {
				continue;
			}
			boolean first = this.versionAllowed;
			this.versionAllowed = false;
			if (first && startsWithKeyword(line, VERSION)) {
				readVersion(line);
				continue;
			}
			return line;
		}
	}

	/**
	 * Returns the next logical line: a line and the lines that continue it, without the
	 * comments, which are skipped along with what continues them. A blank line, which
	 * ends a record, is returned as an empty string. Returns {@code null} at the end.
	 */
	private String readLogicalLine() throws IOException {
		while (true) {
			String physical = takePhysicalLine();
			if (physical == null) {
				return null;
			}
			this.logicalLineNumber = this.lineNumber;
			if (physical.startsWith(" ")) {
				throw recordError("A line that starts with a space continues the line before it, and there is none");
			}
			if (physical.isEmpty()) {
				return "";
			}
			boolean comment = physical.charAt(0) == '#';
			StringBuilder logical = new StringBuilder(physical);
			String next;
			while ((next = readPhysicalLine()) != null && next.startsWith(" ")) {
				if (!comment) {
					if (logical.length() + next.length() - 1 > this.maxAttributeLength) {
						throw tooLong();
					}
					logical.append(next, 1, next.length());
				}
			}
			this.pendingLine = next;
			if (!comment) {
				return logical.toString();
			}
		}
	}

	private String takePhysicalLine() throws IOException {
		if (this.pendingLine != null) {
			String line = this.pendingLine;
			this.pendingLine = null;
			return line;
		}
		return readPhysicalLine();
	}

	/**
	 * Reads a line that ends in LF or CRLF, or at the end of the stream. Returns
	 * {@code null} if there is nothing left to read.
	 */
	private String readPhysicalLine() throws IOException {
		StringBuilder line = new StringBuilder();
		int first = this.lineNumber + 1;
		int c;
		while ((c = readChar()) != -1) {
			if (c == '\n') {
				this.lineNumber = first;
				return line.toString();
			}
			if (c == '\r') {
				if (readChar() != '\n') {
					this.lineNumber = first;
					throw recordError("A line must end in LF or CRLF, but a CR is followed by something else");
				}
				this.lineNumber = first;
				return line.toString();
			}
			if (c == BYTE_ORDER_MARK && first == 1 && line.length() == 0) {
				this.lineNumber = first;
				throw recordError("The stream starts with a byte order mark, which RFC 2849 does not allow");
			}
			line.append((char) c);
			if (line.length() > this.maxAttributeLength) {
				this.lineNumber = first;
				throw tooLong();
			}
		}
		if (line.length() == 0) {
			return null;
		}
		this.lineNumber = first;
		return line.toString();
	}

	private int readChar() throws IOException {
		if (this.position >= this.limit) {
			int read = this.reader.read(this.buffer, 0, this.buffer.length);
			if (read < 0) {
				return -1;
			}
			this.position = 0;
			this.limit = read;
		}
		return this.buffer[this.position++];
	}

	private void readVersion(String line) {
		int from = skipSpaces(line, VERSION.length() + 1);
		if (!"1".equals(line.substring(from))) {
			throw recordError("The version must be 1");
		}
	}

	private void readDn(String line, LdapAttributes record) {
		if (!startsWithKeyword(line, DN)) {
			throw recordError("A record must start with a dn line");
		}
		int from = DN.length() + 1;
		String dn;
		if (from < line.length() && line.charAt(from) == ':') {
			byte[] bytes = decodeBase64(line.substring(skipSpaces(line, from + 1)));
			try {
				dn = utf8Decoder().decode(ByteBuffer.wrap(bytes)).toString();
			}
			catch (CharacterCodingException ex) {
				throw new InvalidRecordFormatException(location("The dn is not valid UTF-8"), ex);
			}
		}
		else {
			dn = safeString(line, skipSpaces(line, from));
		}
		try {
			record.setName(LdapUtils.newLdapName(dn));
		}
		catch (org.springframework.ldap.InvalidNameException ex) {
			throw new InvalidRecordFormatException(location("The dn is not a valid distinguished name"), ex);
		}
	}

	private void readAttribute(String line, LdapAttributes record) {
		int colon = line.indexOf(':');
		if (colon <= 0) {
			throw attributeError("An attribute must be a description followed by a colon");
		}
		String description = line.substring(0, colon);
		int semicolon = description.indexOf(';');
		String id = (semicolon < 0) ? description : description.substring(0, semicolon);
		Set<String> options = new LinkedHashSet<>();
		if (!isAttributeType(id)) {
			throw attributeError("An attribute description must start with a name or an object identifier");
		}
		if (semicolon >= 0) {
			for (String option : description.substring(semicolon + 1).split(";", -1)) {
				if (!isOption(option)) {
					throw attributeError("An attribute option can only have letters, digits and hyphens");
				}
				options.add(option);
			}
		}
		if (id.equalsIgnoreCase(DN)) {
			throw recordError("A record must have exactly one dn");
		}
		if (id.equalsIgnoreCase("changetype") || id.equalsIgnoreCase("control")) {
			throw recordError("A change record is not supported");
		}
		Object value = readValue(line, colon + 1);
		Attribute existing = record.get(id);
		if (existing == null) {
			record.put(new LdapAttribute(id, value, options, false));
		}
		else {
			existing.add(value);
		}
	}

	private Object readValue(String line, int from) {
		if (from < line.length() && line.charAt(from) == ':') {
			return decodeBase64(line.substring(skipSpaces(line, from + 1)));
		}
		if (from < line.length() && line.charAt(from) == '<') {
			return url(line.substring(skipSpaces(line, from + 1)));
		}
		return safeString(line, skipSpaces(line, from));
	}

	private String safeString(String line, int from) {
		String value = line.substring(from);
		if (!value.isEmpty() && (value.charAt(0) == ':' || value.charAt(0) == '<')) {
			throw attributeError("A value cannot start with a colon or a less-than sign unless it is encoded");
		}
		if (!value.isEmpty() && value.charAt(value.length() - 1) == ' ') {
			throw attributeError("A value cannot end with a space unless it is encoded");
		}
		for (int i = 0; i < value.length(); i++) {
			char c = value.charAt(i);
			if (isLineBreak(c)) {
				throw attributeError("A value cannot contain NUL, another control character other than a tab, or a "
						+ "character that some readers treat as a line break, unless it is encoded");
			}
			if (this.requireBase64ForNonAscii && c > LAST_ASCII) {
				throw attributeError("A value that has characters that are not ASCII must be base-64 encoded");
			}
		}
		return value;
	}

	/**
	 * Whether the character is a control character other than a tab, or a character that
	 * Unicode defines as a line break, which some readers split lines on, though LDIF
	 * lines end in LF or CRLF only.
	 */
	private static boolean isLineBreak(char c) {
		return (c < ' ' && c != '\t') || c == '\u0085' || c == '\u2028' || c == '\u2029';
	}

	private byte[] decodeBase64(String value) {
		if (value.length() % 4 != 0) {
			throw attributeError("The value is not valid base-64: its length is not a multiple of four");
		}
		try {
			return Base64.getDecoder().decode(value);
		}
		catch (IllegalArgumentException ex) {
			throw new InvalidAttributeFormatException(location("The value is not valid base-64"), ex);
		}
	}

	private URI url(String value) {
		try {
			URI uri = new URI(value);
			if (!uri.isAbsolute()) {
				throw attributeError("A URL must start with a scheme");
			}
			return uri;
		}
		catch (URISyntaxException ex) {
			throw new InvalidAttributeFormatException(location("The value is not a valid URL"), ex);
		}
	}

	private static int skipSpaces(String line, int from) {
		int index = from;
		while (index < line.length() && line.charAt(index) == ' ') {
			index++;
		}
		return index;
	}

	private static boolean startsWithKeyword(String line, String keyword) {
		return line.length() > keyword.length() && line.regionMatches(true, 0, keyword, 0, keyword.length())
				&& line.charAt(keyword.length()) == ':';
	}

	/**
	 * Whether the value is a name that starts with a letter and has only letters, digits
	 * and hyphens, or a numeric object identifier.
	 */
	private static boolean isAttributeType(String value) {
		if (value.isEmpty()) {
			return false;
		}
		if (isDigit(value.charAt(0))) {
			boolean segmentStart = true;
			for (int i = 0; i < value.length(); i++) {
				char c = value.charAt(i);
				if (c == '.') {
					if (segmentStart) {
						return false;
					}
					segmentStart = true;
				}
				else if (isDigit(c)) {
					segmentStart = false;
				}
				else {
					return false;
				}
			}
			return !segmentStart;
		}
		if (!isLetter(value.charAt(0))) {
			return false;
		}
		return isOption(value);
	}

	private static boolean isOption(String value) {
		if (value.isEmpty()) {
			return false;
		}
		for (int i = 0; i < value.length(); i++) {
			char c = value.charAt(i);
			if (!isLetter(c) && !isDigit(c) && c != '-') {
				return false;
			}
		}
		return true;
	}

	private static boolean isLetter(char c) {
		return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z');
	}

	private static boolean isDigit(char c) {
		return c >= '0' && c <= '9';
	}

	private String location(String message) {
		return "Line " + this.logicalLineNumber + ": " + message;
	}

	private InvalidRecordFormatException recordError(String message) {
		return new InvalidRecordFormatException(location(message));
	}

	private InvalidRecordFormatException recordError(String message, int line) {
		return new InvalidRecordFormatException("Line " + line + ": " + message);
	}

	private InvalidAttributeFormatException attributeError(String message) {
		return new InvalidAttributeFormatException(location(message));
	}

	private InvalidRecordFormatException tooLong() {
		return new InvalidRecordFormatException("Line " + this.lineNumber
				+ ": An attribute is longer than the maximum of " + this.maxAttributeLength + " characters");
	}

	/**
	 * A builder of {@link StrictLdifParser}s that has the defaults of the options.
	 */
	public static final class Builder {

		private final InputStream inputStream;

		private boolean caseSensitive = false;

		private int maxAttributeLength = DEFAULT_MAX_ATTRIBUTE_LENGTH;

		private int maxRecordLength = DEFAULT_MAX_RECORD_LENGTH;

		private boolean requireBase64ForNonAscii = false;

		private Predicate<LdapAttributes> recordValidator = (record) -> true;

		private Builder(InputStream inputStream) {
			Assert.notNull(inputStream, "inputStream cannot be null");
			this.inputStream = inputStream;
		}

		/**
		 * Whether the attribute IDs of the {@link LdapAttributes} that the parser returns
		 * are case sensitive. Defaults to {@code false}.
		 * @param caseSensitive whether they are
		 * @return this {@link Builder}
		 */
		public Builder caseSensitive(boolean caseSensitive) {
			this.caseSensitive = caseSensitive;
			return this;
		}

		/**
		 * Sets the longest attribute, in characters, once its folded lines have been
		 * joined. This is the whole of what is written for one value, so it includes the
		 * description (the ID and the options), the colon, and the value. A longer one is
		 * rejected, as is a single line that is longer.
		 * <p>
		 * It limits one value, not an attribute that has many of them, since the values
		 * of attributes with the same name are collected in one attribute. The length of
		 * the record limits those together, see {@link #maxRecordLength(int)}.
		 * <p>
		 * Defaults to {@link #DEFAULT_MAX_ATTRIBUTE_LENGTH}.
		 * @param maxAttributeLength the maximum length, which must be positive
		 * @return this {@link Builder}
		 */
		public Builder maxAttributeLength(int maxAttributeLength) {
			Assert.isTrue(maxAttributeLength > 0, "maxAttributeLength must be positive");
			this.maxAttributeLength = maxAttributeLength;
			return this;
		}

		/**
		 * Sets the longest record, in characters, which is the sum of the length of the
		 * {@code dn:} line and the length of every attribute, once the folded lines of
		 * each have been joined. A longer one is rejected.
		 * <p>
		 * Defaults to {@link #DEFAULT_MAX_RECORD_LENGTH}.
		 * @param maxRecordLength the maximum length, which must be positive
		 * @return this {@link Builder}
		 */
		public Builder maxRecordLength(int maxRecordLength) {
			Assert.isTrue(maxRecordLength > 0, "maxRecordLength must be positive");
			this.maxRecordLength = maxRecordLength;
			return this;
		}

		/**
		 * Whether a value that has characters that are not ASCII has to be base-64
		 * encoded, as RFC 2849 requires. If it does not, such a value can be written as
		 * it is, as UTF-8, which is how many writers do, including
		 * {@link LdapAttributes#toString()}.
		 * <p>
		 * Whatever this is, a value that is not base-64 encoded cannot have a control
		 * character other than a tab, or U+0085, U+2028 or U+2029, since some readers
		 * treat those as line breaks.
		 * <p>
		 * Defaults to {@code false}.
		 * @param requireBase64ForNonAscii whether it has to be
		 * @return this {@link Builder}
		 */
		public Builder requireBase64ForNonAscii(boolean requireBase64ForNonAscii) {
			this.requireBase64ForNonAscii = requireBase64ForNonAscii;
			return this;
		}

		/**
		 * Sets the test that each record has to pass, after it has been read. A record
		 * that fails it is rejected with an {@link InvalidRecordFormatException}.
		 * Defaults to a test that every record passes.
		 * @param recordValidator the test
		 * @return this {@link Builder}
		 */
		public Builder recordValidator(Predicate<LdapAttributes> recordValidator) {
			Assert.notNull(recordValidator, "recordValidator cannot be null");
			this.recordValidator = recordValidator;
			return this;
		}

		/**
		 * Builds the parser.
		 * @return a parser that reads the stream
		 */
		public StrictLdifParser build() {
			return new StrictLdifParser(this);
		}

	}

}

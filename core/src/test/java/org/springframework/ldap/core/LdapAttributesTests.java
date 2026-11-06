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

package org.springframework.ldap.core;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.util.Base64;

import org.junit.jupiter.api.Test;

import org.springframework.ldap.support.LdapUtils;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for the LDIF output of {@link LdapAttributes#toString()}.
 */
@SuppressWarnings("deprecation")
public class LdapAttributesTests {

	@Test
	public void toStringWhenValueIsSafeThenWritesValueAsIs() {
		LdapAttributes attributes = attributes("description", "a plain value");
		assertThat(attributes.toString()).isEqualTo("dn: cn=john\ndescription: a plain value\n");
	}

	@Test
	public void toStringWhenValueIsNonAsciiThenWritesValueAsIs() {
		LdapAttributes attributes = attributes("description", "Jürgen");
		assertThat(attributes.toString()).isEqualTo("dn: cn=john\ndescription: Jürgen\n");
	}

	@Test
	public void toStringWhenValueContainsLineBreaksThenEncodesValue() {
		String value = "hello\nuserPassword: pwned\n\ndn: cn=injected\nobjectClass: top\ncn: injected";
		LdapAttributes attributes = attributes("description", value);
		assertThat(unfold(attributes.toString())).isEqualTo("dn: cn=john\ndescription:: " + base64(value) + "\n");
	}

	@Test
	public void toStringWhenValueContainsCarriageReturnThenEncodesValue() {
		LdapAttributes attributes = attributes("description", "x\ry");
		assertThat(attributes.toString()).isEqualTo("dn: cn=john\ndescription:: " + base64("x\ry") + "\n");
	}

	@Test
	public void toStringWhenValueContainsNulThenEncodesValue() {
		LdapAttributes attributes = attributes("description", "x\u0000y");
		assertThat(attributes.toString()).isEqualTo("dn: cn=john\ndescription:: " + base64("x\u0000y") + "\n");
	}

	@Test
	public void toStringWhenValueStartsWithUnsafeInitialCharacterThenEncodesValue() {
		for (String value : new String[] { " leading", ":colon", "<less" }) {
			LdapAttributes attributes = attributes("description", value);
			assertThat(attributes.toString()).isEqualTo("dn: cn=john\ndescription:: " + base64(value) + "\n");
		}
	}

	@Test
	public void toStringWhenValueContainsUnsafeInitialCharactersAfterTheFirstThenWritesValueAsIs() {
		LdapAttributes attributes = attributes("description", "a :<b");
		assertThat(attributes.toString()).isEqualTo("dn: cn=john\ndescription: a :<b\n");
	}

	@Test
	public void toStringWhenValueIsEmptyThenWritesValueAsIs() {
		LdapAttributes attributes = attributes("description", "");
		assertThat(attributes.toString()).isEqualTo("dn: cn=john\ndescription: \n");
	}

	@Test
	public void toStringWhenValueIsVeryLongThenDoesNotOverflowTheStack() {
		String value = "a".repeat(2_000_000);
		assertThat(attributes("description", value).toString()).isEqualTo("dn: cn=john\ndescription: " + value + "\n");
		assertThat(attributes("description", value + "\n").toString()).startsWith("dn: cn=john\ndescription:: ");
	}

	@Test
	public void toStringWhenValueIsNotAStringThenEncodesItsStringForm() {
		Object value = new Object() {
			@Override
			public String toString() {
				return "x\nuserPassword: pwned";
			}
		};
		LdapAttributes attributes = new LdapAttributes();
		attributes.setName(LdapUtils.newLdapName("cn=john"));
		attributes.put(new LdapAttribute("description", value));
		assertThat(unfold(attributes.toString()))
			.isEqualTo("dn: cn=john\ndescription:: " + base64("x\nuserPassword: pwned") + "\n");
	}

	@Test
	public void toStringWhenBinaryAndUriValuesThenKeepsTheirEncodings() {
		LdapAttributes attributes = new LdapAttributes();
		attributes.setName(LdapUtils.newLdapName("cn=john"));
		attributes.put(new LdapAttribute("photo", new byte[] { 1, 2, 3 }));
		attributes.put(new LdapAttribute("labeledURI", URI.create("https://example.org/a")));
		assertThat(attributes.toString()).contains("photo:: AQID\n").contains("labeledURI:< https://example.org/a\n");
	}

	@Test
	public void toStringWhenDefaultCharsetIsNotUtf8ThenEncodesDnAsUtf8() throws Exception {
		// the default charset is fixed when the JVM starts, so run in one that is not
		// UTF-8
		String java = Paths.get(System.getProperty("java.home"), "bin", "java").toString();
		ProcessBuilder builder = new ProcessBuilder(java, "-Dfile.encoding=ISO-8859-1", "-cp",
				System.getProperty("java.class.path"), DnWriter.class.getName());
		Process process = builder.redirectError(ProcessBuilder.Redirect.INHERIT).start();
		ByteArrayOutputStream output = new ByteArrayOutputStream();
		try (InputStream in = process.getInputStream()) {
			byte[] buffer = new byte[1024];
			for (int read = in.read(buffer); read != -1; read = in.read(buffer)) {
				output.write(buffer, 0, read);
			}
		}
		assertThat(process.waitFor()).as(output.toString("UTF-8")).isEqualTo(0);
		assertThat(output.toString("UTF-8")).isEqualTo("dn:: " + base64("cn=J\u00fcrgen") + "\n");
	}

	private static LdapAttributes attributes(String id, String value) {
		LdapAttributes attributes = new LdapAttributes();
		attributes.setName(LdapUtils.newLdapName("cn=john"));
		attributes.put(new LdapAttribute(id, value));
		return attributes;
	}

	// base-64 output is folded at 76 columns; a line that starts with a space continues
	// the
	// previous one
	private static String unfold(String ldif) {
		return ldif.replace("\n ", "");
	}

	private static String base64(String value) {
		return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
	}

	// runs in a JVM whose default charset is not UTF-8
	public static final class DnWriter {

		public static void main(String[] args) throws Exception {
			LdapAttributes attributes = new LdapAttributes();
			attributes.setName(LdapUtils.newLdapName("cn=J\u00fcrgen"));
			PrintStream out = new PrintStream(System.out, true, "UTF-8");
			out.print(attributes);
		}

	}

}

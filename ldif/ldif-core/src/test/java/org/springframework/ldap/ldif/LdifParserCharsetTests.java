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

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.util.Base64;

import org.junit.jupiter.api.Test;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.ldap.core.LdapAttributes;
import org.springframework.ldap.ldif.parser.LdifParser;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests that {@link LdifParser} reads a base-64 encoded DN as UTF-8, whatever the default
 * charset is.
 */
@SuppressWarnings("deprecation")
public class LdifParserCharsetTests {

	@Test
	public void getRecordWhenDefaultCharsetIsNotUtf8ThenDecodesBase64DnAsUtf8() throws Exception {
		// the default charset is fixed when the JVM starts, so run in one that is not
		// UTF-8
		String java = Paths.get(System.getProperty("java.home"), "bin", "java").toString();
		ProcessBuilder builder = new ProcessBuilder(java, "-Dfile.encoding=ISO-8859-1", "-cp",
				System.getProperty("java.class.path"), DnReader.class.getName());
		Process process = builder.redirectError(ProcessBuilder.Redirect.INHERIT).start();
		ByteArrayOutputStream output = new ByteArrayOutputStream();
		try (InputStream in = process.getInputStream()) {
			byte[] buffer = new byte[1024];
			for (int read = in.read(buffer); read != -1; read = in.read(buffer)) {
				output.write(buffer, 0, read);
			}
		}
		assertThat(process.waitFor()).as(output.toString("UTF-8")).isEqualTo(0);
		assertThat(output.toString("UTF-8")).isEqualTo("cn=J\u00fcrgen");
	}

	// runs in a JVM whose default charset is not UTF-8
	public static final class DnReader {

		public static void main(String[] args) throws Exception {
			String dn = Base64.getEncoder().encodeToString("cn=J\u00fcrgen".getBytes(StandardCharsets.UTF_8));
			String ldif = "dn:: " + dn + "\nobjectClass: top\ncn: Juergen\n";
			LdifParser parser = new LdifParser(new ByteArrayResource(ldif.getBytes(StandardCharsets.UTF_8)));
			parser.open();
			LdapAttributes record = parser.getRecord();
			new PrintStream(System.out, true, "UTF-8").print(record.getDN());
		}

	}

}

/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.ldif;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import org.junit.jupiter.api.Test;

import org.springframework.ldap.ldif.parser.LdifParser;
import org.springframework.ldap.schema.BasicSchemaSpecification;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Mattias Hellborg Arthursson
 */
@SuppressWarnings("deprecation")
public class Ldap233LdifParserTests {

	/**
	 * This previously went into endless loop.
	 * @throws IOException
	 */
	@Test
	public void ldap233Test() throws IOException {
		File testFile = File.createTempFile("ldapTest", ".ldif");
		Files.write(testFile.toPath(), "This is just some random text".getBytes());

		LdifParser parser = new LdifParser(testFile);
		parser.setRecordSpecification(new BasicSchemaSpecification());
		parser.open();
		assertThat(parser.getRecord()).isNull();

		testFile.delete();
	}

}

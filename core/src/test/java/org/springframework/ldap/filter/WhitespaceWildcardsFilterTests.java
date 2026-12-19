/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.filter;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for the WhitespaceWildcardsFilter class.
 *
 * @author Adam Skogman
 */
public class WhitespaceWildcardsFilterTests {

	@Test
	public void testEncodeValue_blank() {

		// blank
		assertThat("*").isEqualTo(new WhitespaceWildcardsFilter("cn", null).getEncodedValue());
		assertThat("*").isEqualTo(new WhitespaceWildcardsFilter("cn", " ").getEncodedValue());
		assertThat("*").isEqualTo(new WhitespaceWildcardsFilter("cn", "  ").getEncodedValue());
		assertThat("*").isEqualTo(new WhitespaceWildcardsFilter("cn", "\t").getEncodedValue());

	}

	@Test
	public void testEncodeValue_normal() {

		assertThat("*foo*").isEqualTo(new WhitespaceWildcardsFilter("cn", "foo").getEncodedValue());
		assertThat("*foo*bar*").isEqualTo(new WhitespaceWildcardsFilter("cn", "foo bar").getEncodedValue());
		assertThat(new WhitespaceWildcardsFilter("cn", " foo bar ").getEncodedValue()).isEqualTo("*foo*bar*");
		assertThat(new WhitespaceWildcardsFilter("cn", " \t foo \n bar \r ").getEncodedValue()).isEqualTo("*foo*bar*");
	}

	@Test
	public void testEncodeValue_escape() {

		assertThat("*\\28\\2a\\29*").isEqualTo(new WhitespaceWildcardsFilter("cn", "(*)").getEncodedValue());
		assertThat("*\\2a*").isEqualTo(new WhitespaceWildcardsFilter("cn", "*").getEncodedValue());
		assertThat("*\\5c*").isEqualTo(new WhitespaceWildcardsFilter("cn", " \\ ").getEncodedValue());

	}

}

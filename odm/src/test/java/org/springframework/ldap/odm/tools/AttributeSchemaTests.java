/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.odm.tools;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/**
 * Tests for {@link AttributeSchema}
 */
class AttributeSchemaTests {

	@Test
	void getJavaNameStripsHyphens() {
		AttributeSchema attributeSchema = new AttributeSchema("some-attribute-name", "syntax", true, false, false,
				false, "String");

		assertThat(attributeSchema.getJavaName()).isEqualTo("someattributename");
	}

	@Test
	void constructorWhenNameContainsCharactersInvalidInAJavaIdentifierThenThrows() {
		assertThatExceptionOfType(IllegalArgumentException.class)
			.isThrownBy(() -> new AttributeSchema("foo;bar", "syntax", true, false, false, false, "String"));
	}

	@Test
	void constructorWhenNameContainsBracesThenThrows() {
		assertThatExceptionOfType(IllegalArgumentException.class)
			.isThrownBy(() -> new AttributeSchema("foo{bar}", "syntax", true, false, false, false, "String"));
	}

	@Test
	void constructorWhenNameStartsWithADigitThenThrows() {
		assertThatExceptionOfType(IllegalArgumentException.class)
			.isThrownBy(() -> new AttributeSchema("1leadingDigit", "syntax", true, false, false, false, "String"));
	}

	@Test
	void constructorWhenNameContainsWhitespaceThenThrows() {
		assertThatExceptionOfType(IllegalArgumentException.class)
			.isThrownBy(() -> new AttributeSchema("foo bar", "syntax", true, false, false, false, "String"));
	}

}

/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.core;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.fail;

/**
 * Unit tests for {@link DistinguishedNameEditor}.
 *
 * @author Mattias Hellborg Arthursson
 */
public class DistinguishedNameEditorTests {

	private DistinguishedNameEditor tested;

	@BeforeEach
	public void setUp() throws Exception {
		this.tested = new DistinguishedNameEditor();
	}

	@Test
	public void testSetAsText() throws Exception {
		String expectedDn = "dc=jayway, dc=se";

		this.tested.setAsText(expectedDn);
		DistinguishedName result = (DistinguishedName) this.tested.getValue();
		assertThat(result).isEqualTo(new DistinguishedName(expectedDn));

		try {
			result.getNames().add(new LdapRdn("cn", "john doe"));
			fail("UnsupportedOperationException expected");
		}
		catch (UnsupportedOperationException expected) {
			assertThat(true).isTrue();
		}
	}

	@Test
	public void testSetAsTextNullValue() throws Exception {
		this.tested.setAsText(null);
		Object result = this.tested.getValue();
		assertThat(result).isNull();
	}

	@Test
	public void testGetAsText() throws Exception {
		String expectedDn = "dc=jayway,dc=se";
		this.tested.setValue(new DistinguishedName(expectedDn));
		String text = this.tested.getAsText();
		assertThat(text).isEqualTo(expectedDn);
	}

	@Test
	public void testGetAsTextNullValue() throws Exception {
		this.tested.setValue(null);
		String text = this.tested.getAsText();
		assertThat(text).isNull();
	}

}

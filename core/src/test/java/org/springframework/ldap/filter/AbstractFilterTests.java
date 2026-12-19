/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.filter;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Adam Skogman
 */
public class AbstractFilterTests {

	/*
	 * Test for String encode()
	 */
	@Test
	public void testEncode() {
		AbstractFilter af = new AbstractFilter() {
			public StringBuffer encode(StringBuffer buff) {
				return buff.append("foo");
			}
		};

		assertThat(af.encode()).isEqualTo("foo");

	}

	/*
	 * Test for toString()
	 */
	@Test
	public void testToString() {

		AbstractFilter af = new AbstractFilter() {
			public StringBuffer encode(StringBuffer buff) {
				return buff.append("foo");
			}
		};

		assertThat(af.toString()).isEqualTo("foo");

	}

}

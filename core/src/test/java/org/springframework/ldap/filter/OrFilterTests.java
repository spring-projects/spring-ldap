/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.filter;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for the OrFilter class.
 *
 * @author Adam Skogman
 */
public class OrFilterTests {

	@Test
	public void testZero() {
		OrFilter of = new OrFilter();

		assertThat(of.encode()).isEqualTo("");
	}

	@Test
	public void testOne() {
		OrFilter of = new OrFilter().or(new EqualsFilter("a", "b"));

		assertThat(of.encode()).isEqualTo("(a=b)");
	}

	@Test
	public void testTwo() {
		OrFilter of = new OrFilter().or(new EqualsFilter("a", "b")).or(new EqualsFilter("c", "d"));

		assertThat(of.encode()).isEqualTo("(|(a=b)(c=d))");
	}

	@Test
	public void testThree() {
		OrFilter of = new OrFilter().or(new EqualsFilter("a", "b"))
			.or(new EqualsFilter("c", "d"))
			.or(new EqualsFilter("e", "f"));

		assertThat(of.encode()).isEqualTo("(|(a=b)(c=d)(e=f))");
	}

}

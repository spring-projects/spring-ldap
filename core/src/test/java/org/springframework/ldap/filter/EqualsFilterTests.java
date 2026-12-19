/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.filter;

import com.gargoylesoftware.base.testing.EqualsTester;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Adam Skogman
 */
public class EqualsFilterTests {

	@Test
	public void testEncode() {

		EqualsFilter eqq = new EqualsFilter("foo", "*bar(fie)");

		StringBuffer buff = new StringBuffer();
		eqq.encode(buff);

		assertThat(buff.toString()).isEqualTo("(foo=\\2abar\\28fie\\29)");

	}

	@Test
	public void testEncodeInt() {

		EqualsFilter eqq = new EqualsFilter("foo", 456);

		StringBuffer buff = new StringBuffer();
		eqq.encode(buff);

		assertThat(buff.toString()).isEqualTo("(foo=456)");

	}

	@Test
	public void testEquals() {
		EqualsFilter originalObject = new EqualsFilter("a", "b");
		EqualsFilter identicalObject = new EqualsFilter("a", "b");
		EqualsFilter differentObject = new EqualsFilter("b", "b");
		EqualsFilter subclassObject = new EqualsFilter("a", "b") {
		};

		new EqualsTester(originalObject, identicalObject, differentObject, subclassObject);
	}

}

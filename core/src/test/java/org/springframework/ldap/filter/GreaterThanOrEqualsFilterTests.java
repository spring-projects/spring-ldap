/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.filter;

import com.gargoylesoftware.base.testing.EqualsTester;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Mattias Hellborg Arthursson
 */
public class GreaterThanOrEqualsFilterTests {

	@Test
	public void testEncode() {

		GreaterThanOrEqualsFilter eqq = new GreaterThanOrEqualsFilter("foo", "*bar(fie)");

		StringBuffer buff = new StringBuffer();
		eqq.encode(buff);

		assertThat(buff.toString()).isEqualTo("(foo>=\\2abar\\28fie\\29)");

	}

	@Test
	public void testEncodeInt() {

		GreaterThanOrEqualsFilter eqq = new GreaterThanOrEqualsFilter("foo", 456);

		StringBuffer buff = new StringBuffer();
		eqq.encode(buff);

		assertThat(buff.toString()).isEqualTo("(foo>=456)");

	}

	@Test
	public void testEquals() {
		String attribute = "a";
		String value = "b";
		GreaterThanOrEqualsFilter originalObject = new GreaterThanOrEqualsFilter(attribute, value);
		GreaterThanOrEqualsFilter identicalObject = new GreaterThanOrEqualsFilter(attribute, value);
		GreaterThanOrEqualsFilter differentObject = new GreaterThanOrEqualsFilter(attribute, "c");
		GreaterThanOrEqualsFilter subclassObject = new GreaterThanOrEqualsFilter(attribute, value) {
		};

		new EqualsTester(originalObject, identicalObject, differentObject, subclassObject);
	}

}

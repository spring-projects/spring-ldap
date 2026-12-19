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
public class LessThanOrEqualsFilterTests {

	@Test
	public void testEncode() {

		LessThanOrEqualsFilter eqq = new LessThanOrEqualsFilter("foo", "*bar(fie)");

		StringBuffer buff = new StringBuffer();
		eqq.encode(buff);

		assertThat(buff.toString()).isEqualTo("(foo<=\\2abar\\28fie\\29)");

	}

	@Test
	public void testEncodeInt() {

		LessThanOrEqualsFilter eqq = new LessThanOrEqualsFilter("foo", 456);

		StringBuffer buff = new StringBuffer();
		eqq.encode(buff);

		assertThat(buff.toString()).isEqualTo("(foo<=456)");

	}

	@Test
	public void testEquals() {
		String attribute = "a";
		String value = "b";
		LessThanOrEqualsFilter originalObject = new LessThanOrEqualsFilter(attribute, value);
		LessThanOrEqualsFilter identicalObject = new LessThanOrEqualsFilter(attribute, value);
		LessThanOrEqualsFilter differentObject = new LessThanOrEqualsFilter(attribute, "c");
		LessThanOrEqualsFilter subclassObject = new LessThanOrEqualsFilter(attribute, value) {
		};

		new EqualsTester(originalObject, identicalObject, differentObject, subclassObject);
	}

}

/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.filter;

import com.gargoylesoftware.base.testing.EqualsTester;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test for the {@link LikeFilter} class.
 *
 * @author Anders Henja
 */
public class LikeFilterTests {

	@Test
	public void testEncodeValue_blank() {
		assertThat("").isEqualTo(new LikeFilter("cn", null).getEncodedValue());
		assertThat(" ").isEqualTo(new LikeFilter("cn", " ").getEncodedValue());
	}

	@Test
	public void testEncodeValue_normal() {
		assertThat("foo").isEqualTo(new LikeFilter("cn", "foo").getEncodedValue());
		assertThat("foo*bar").isEqualTo(new LikeFilter("cn", "foo*bar").getEncodedValue());
		assertThat("*foo*bar*").isEqualTo(new LikeFilter("cn", "*foo*bar*").getEncodedValue());
		assertThat("**foo**bar**").isEqualTo(new LikeFilter("cn", "**foo**bar**").getEncodedValue());
	}

	@Test
	public void testEncodeValue_escape() {
		assertThat("*\\28*\\29*").isEqualTo(new LikeFilter("cn", "*(*)*").getEncodedValue());
		assertThat("*\\5c2a*").isEqualTo(new LikeFilter("cn", "*\\2a*").getEncodedValue());
	}

	@Test
	public void testEquals() {
		String attribute = "a";
		String value = "b";
		LikeFilter originalObject = new LikeFilter(attribute, value);
		LikeFilter identicalObject = new LikeFilter(attribute, value);
		LikeFilter differentObject = new LikeFilter(attribute, "c");
		// can not create a subclass of LikeFilter because it is final
		LikeFilter subclassObject = null;

		new EqualsTester(originalObject, identicalObject, differentObject, subclassObject);
	}

}

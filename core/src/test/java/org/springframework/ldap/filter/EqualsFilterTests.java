/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.filter;

import com.gargoylesoftware.base.testing.EqualsTester;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

/**
 * Test for the {@link EqualsFilter} class.
 *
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

	// gh-634
	@Test
	public void encodeWhenBinaryThenEscapesEachByteOnce() {
		byte[] guid = { (byte) 0x90, (byte) 0xd1, (byte) 0xc6, (byte) 0x8e, 0x01, (byte) 0xbe, 0x44, (byte) 0x85 };
		EqualsFilter eqq = new EqualsFilter("objectGUID", guid);

		assertThat(eqq.encode()).isEqualTo("(objectGUID=\\90\\d1\\c6\\8e\\01\\be\\44\\85)");
	}

	@Test
	public void encodeWhenBinaryThenEscapesEveryByte() {
		byte[] value = { 0x00, 0x2a, 0x5c, 0x7f, (byte) 0x80, (byte) 0x90, (byte) 0xff, 0x41 };
		EqualsFilter eqq = new EqualsFilter("objectGUID", value);

		assertThat(eqq.encode()).isEqualTo("(objectGUID=\\00\\2a\\5c\\7f\\80\\90\\ff\\41)");
	}

	@Test
	public void encodeWhenEmptyBinaryThenEmptyValue() {
		EqualsFilter eqq = new EqualsFilter("objectGUID", new byte[0]);

		assertThat(eqq.encode()).isEqualTo("(objectGUID=)");
	}

	@Test
	public void constructWhenNullBinaryThenIllegalArgumentException() {
		assertThatIllegalArgumentException().isThrownBy(() -> new EqualsFilter("objectGUID", (byte[]) null));
	}

	@Test
	public void equalsWhenBinaryAndStringWithSameTextThenNotEqual() {
		EqualsFilter binary = new EqualsFilter("objectGUID", new byte[] { (byte) 0x90, (byte) 0xd1 });
		EqualsFilter string = new EqualsFilter("objectGUID", "\\90\\d1");

		assertThat(string.encode()).isEqualTo("(objectGUID=\\5c90\\5cd1)");
		assertThat(binary).isNotEqualTo(string);
		assertThat(binary).isEqualTo(new EqualsFilter("objectGUID", new byte[] { (byte) 0x90, (byte) 0xd1 }));
		assertThat(binary).hasSameHashCodeAs(new EqualsFilter("objectGUID", new byte[] { (byte) 0x90, (byte) 0xd1 }));
	}

	@Test
	public void testEquals() {
		EqualsFilter originalObject = new EqualsFilter("a", "b");
		EqualsFilter identicalObject = new EqualsFilter("a", "b");
		EqualsFilter differentObject = new EqualsFilter("b", "b");
		// can not create a subclass of EqualsFilter because it is final
		EqualsFilter subclassObject = null;

		new EqualsTester(originalObject, identicalObject, differentObject, subclassObject);
	}

}

/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.core;

import javax.naming.directory.Attribute;
import javax.naming.directory.ModificationItem;

import static org.assertj.core.api.Assertions.assertThat;

final class TestModificationItems {

	private TestModificationItems() {

	}

	static ModificationItem add(String name, Object... values) {
		return add(TestNameAwareAttributes.attribute(name, values));
	}

	static ModificationItem add(Attribute attribute) {
		return new ModificationItem(MockDirContext.ADD_ATTRIBUTE, attribute);
	}

	static ModificationItem replace(String name, Object... values) {
		return remove(name, TestNameAwareAttributes.attribute(name, values));
	}

	static ModificationItem replace(Attribute attribute) {
		return new ModificationItem(MockDirContext.REPLACE_ATTRIBUTE, attribute);
	}

	static ModificationItem remove(String name, Object... values) {
		return remove(TestNameAwareAttributes.attribute(name, values));
	}

	static ModificationItem remove(Attribute attribute) {
		return new ModificationItem(MockDirContext.REMOVE_ATTRIBUTE, attribute);
	}

	static void assertEquals(ModificationItem actual, ModificationItem expected) {
		assertThat(actual.getAttribute()).isEqualTo(expected.getAttribute());
		assertThat(actual.getModificationOp()).isEqualTo(expected.getModificationOp());
	}

}

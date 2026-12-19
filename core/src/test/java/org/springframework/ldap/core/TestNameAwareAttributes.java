/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.core;

final class TestNameAwareAttributes {

	private TestNameAwareAttributes() {

	}

	static NameAwareAttributes attributes() {
		NameAwareAttributes attributes = new NameAwareAttributes();
		attributes.put(attribute());
		return attributes;
	}

	static NameAwareAttributes attributes(NameAwareAttribute... list) {
		NameAwareAttributes attributes = new NameAwareAttributes();
		for (NameAwareAttribute attribute : list) {
			attributes.put(attribute);
		}
		return attributes;
	}

	static NameAwareAttribute attribute() {
		return new NameAwareAttribute("name", "value");
	}

	static NameAwareAttribute attribute(String name, Object... values) {
		NameAwareAttribute attribute = new NameAwareAttribute(name);
		for (Object value : values) {
			attribute.add(value);
		}
		return attribute;
	}

}

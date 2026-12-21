/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.filter;

import java.util.Objects;

/**
 * A convenience class that combines {@code NOT} behavior with {@code present} behavior to
 * allow the user to check for the non-existence of an attribute. For an attribute to be
 * {@code NOT present} it must not have any values set. To filter on attributes at are
 * {@code present} use the {@link PresentFilter}.
 *
 * <pre>
 * NotPresentFilter filter = new NotPresentFilter(&quot;foo&quot;);
 * System.out.println(filter.encode());
 * </pre>
 *
 * would result in:
 *
 * <pre>
 *  (!(foo=*))
 * </pre>
 *
 * @author Jordan Hein
 * @author Ngoc Nhan
 */
public class NotPresentFilter extends AbstractFilter {

	private final String attribute;

	/**
	 * Creates a new instance of a not present filter for a particular attribute.
	 * @param attribute the attribute expected to be not-present (ie, unset, or null).
	 * @throws IllegalArgumentException if the attribute is not a valid RFC 4512 attribute
	 * description
	 */
	public NotPresentFilter(String attribute) {
		this.attribute = AttributeDescriptions.validate(attribute);
	}

	public StringBuffer encode(StringBuffer buff) {
		buff.append("(!(");
		buff.append(this.attribute);
		buff.append("=*))");
		return buff;
	}

	@Override
	public boolean equals(Object o) {

		if (this == o) {
			return true;
		}

		if (!(o instanceof NotPresentFilter that) || this.getClass() != that.getClass()) {
			return false;
		}

		return Objects.equals(this.attribute, that.attribute);
	}

	@Override
	public int hashCode() {
		return this.attribute.hashCode();
	}

}

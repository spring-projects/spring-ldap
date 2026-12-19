/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.filter;

/**
 * A convenience class that combines {@code NOT} behavior with {@code present} behavior to
 * allow the user to check for the non-existence of a attribute. For an attribute to be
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
 */
public class NotPresentFilter extends AbstractFilter {

	private String attribute;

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
		if (o == null || getClass() != o.getClass()) {
			return false;
		}

		NotPresentFilter that = (NotPresentFilter) o;

		if ((this.attribute != null) ? !this.attribute.equals(that.attribute) : that.attribute != null) {
			return false;
		}

		return true;
	}

	@Override
	public int hashCode() {
		return (this.attribute != null) ? this.attribute.hashCode() : 0;
	}

}

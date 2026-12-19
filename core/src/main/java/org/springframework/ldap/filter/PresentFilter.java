/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.filter;

/**
 * Filter that allows the user to check for the existence of a attribute. For an attribute
 * to be {@code 'present'} it must contain a value. Attributes that do not contain a value
 * are {@code 'NOT present'}. To filter on attributes that are {@code 'NOT present'} use
 * the {@link NotPresentFilter} or use this filter in combination with a {@link NotFilter}
 * .
 *
 * <pre>
 * PresentFilter filter = new PresentFilter(&quot;foo&quot;);
 * System.out.println(filter.encode());
 * </pre>
 *
 * would result in:
 *
 * <pre>
 *  (foo=*)
 * </pre>
 *
 * @author Jordan Hein
 */
public class PresentFilter extends AbstractFilter {

	private String attribute;

	/**
	 * Creates a new instance of a present filter for a particular attribute.
	 * @param attribute the attribute expected to be present (ie, contains a value).
	 * @throws IllegalArgumentException if the attribute is not a valid RFC 4512 attribute
	 * description
	 */
	public PresentFilter(String attribute) {
		this.attribute = AttributeDescriptions.validate(attribute);
	}

	public StringBuffer encode(StringBuffer buff) {
		buff.append("(");
		buff.append(this.attribute);
		buff.append("=*)");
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

		PresentFilter that = (PresentFilter) o;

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

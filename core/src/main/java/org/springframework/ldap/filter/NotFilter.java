/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.filter;

import org.springframework.util.Assert;

/**
 * A filter for 'not'. The following code:
 *
 * <pre>
 * Filter filter = new NotFilter(new EqualsFilter(&quot;cn&quot;, &quot;foo&quot;);
 * System.out.println(filter.encode());
 * </pre>
 *
 * would result in:
 *
 * <pre>
 * (!(cn = foo))
 * </pre>
 *
 * @author Adam Skogman
 */
public class NotFilter extends AbstractFilter {

	private final Filter filter;

	/**
	 * Create a filter that negates the outcome of the given <code>filter</code>.
	 * @param filter The filter that should be negated.
	 */
	public NotFilter(Filter filter) {
		Assert.notNull(filter, "Filter must not be null");
		this.filter = filter;
	}

	public StringBuffer encode(StringBuffer buff) {

		buff.append("(!");
		this.filter.encode(buff);
		buff.append(')');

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

		NotFilter notFilter = (NotFilter) o;

		if ((this.filter != null) ? !this.filter.equals(notFilter.filter) : notFilter.filter != null) {
			return false;
		}

		return true;
	}

	@Override
	public int hashCode() {
		return (this.filter != null) ? this.filter.hashCode() : 0;
	}

}

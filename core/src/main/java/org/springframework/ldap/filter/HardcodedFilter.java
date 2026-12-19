/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.filter;

import org.springframework.util.StringUtils;

/**
 * Allows hard coded parts to be included in a search filter. Particularly useful if some
 * filters are specified in configuration files and these should be combined with other
 * ones.
 *
 * <pre>
 * Filter filter = new HardcodedFilter(&quot;(&amp;(objectClass=user)(!(objectClass=computer)))&quot;);
 * System.out.println(filter.toString());
 * </pre>
 *
 * would result in: <code>(&amp;(objectClass=user)(!(objectClass=computer)))</code>
 * <p>
 * <b>Note 1</b>: If the definition is in XML you will need to properly encode any special
 * characters so that they are valid in an XML file, e.g. &quot;&amp;&quot; needs to be
 * encoded as &quot;&amp;amp;&quot;, e.g. <pre>
 * &lt;bean class="MyClass"&gt;
 *   &lt;property name="filter" value="(&amp;amp;(objectClass=user)(!(objectClass=computer)))" /&gt;
 * &lt;/bean&gt;
 * </pre>
 * <p>
 * <b>Note 2</b>: There will be no validation to ensure that the supplied filter is valid.
 * Using this implementation to build filters from user input is strongly discouraged.
 * <p>
 *
 * @author Justen Stepka
 * @author Mathieu Larchet
 */
public class HardcodedFilter extends AbstractFilter {

	private String filter;

	/**
	 * The hardcoded string to be used for this filter.
	 * @param filter the hardcoded filter string.
	 */
	public HardcodedFilter(String filter) {
		this.filter = filter;
	}

	public StringBuffer encode(StringBuffer buff) {
		if (!StringUtils.hasLength(this.filter)) {
			return buff;
		}

		buff.append(this.filter);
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

		HardcodedFilter that = (HardcodedFilter) o;

		if ((this.filter != null) ? !this.filter.equals(that.filter) : that.filter != null) {
			return false;
		}

		return true;
	}

	@Override
	public int hashCode() {
		return (this.filter != null) ? this.filter.hashCode() : 0;
	}

}

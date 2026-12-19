/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.filter;

import java.util.Collection;
import java.util.LinkedList;
import java.util.List;

/**
 * Abstract superclass for binary logical operations, that is &quot;AND&quot; and
 * &quot;OR&quot; operations.
 *
 * @author Mattias Hellborg Arthursson
 */
public abstract class BinaryLogicalFilter extends AbstractFilter {

	private List<Filter> queryList = new LinkedList<>();

	public StringBuffer encode(StringBuffer buff) {
		if (this.queryList.size() <= 0) {

			// only output query if contains anything
			return buff;

		}
		else if (this.queryList.size() == 1) {

			// don't add the &
			Filter query = this.queryList.get(0);
			return query.encode(buff);

		}
		else {
			buff.append("(").append(getLogicalOperator());

			for (Filter query : this.queryList) {
				query.encode(buff);
			}

			buff.append(")");

			return buff;
		}
	}

	/**
	 * Implement this in subclass to return the logical operator, for example
	 * &quot;&amp;&quot;.
	 * @return the logical operator.
	 */
	protected abstract String getLogicalOperator();

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}

		BinaryLogicalFilter that = (BinaryLogicalFilter) o;

		if ((this.queryList != null) ? !this.queryList.equals(that.queryList) : that.queryList != null) {
			return false;
		}

		return true;
	}

	@Override
	public int hashCode() {
		return (this.queryList != null) ? this.queryList.hashCode() : 0;
	}

	/**
	 * Add a query to this logical operation.
	 * @param query the query to add.
	 * @return This instance.
	 */
	public final BinaryLogicalFilter append(Filter query) {
		this.queryList.add(query);
		return this;
	}

	public final BinaryLogicalFilter appendAll(Collection<Filter> subQueries) {
		this.queryList.addAll(subQueries);
		return this;
	}

}

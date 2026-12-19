/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.query;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

import javax.naming.Name;

import org.jspecify.annotations.Nullable;

import org.springframework.ldap.filter.Filter;

/**
 * Default implementation of {@link AppendableContainerCriteria}.
 *
 * @author Mattias Hellborg Arthursson
 * @since 2.0
 */
class DefaultContainerCriteria implements AppendableContainerCriteria {

	private final Set<Filter> filters = new LinkedHashSet<>();

	private final LdapQuery topQuery;

	private @Nullable CriteriaContainerType type;

	DefaultContainerCriteria(LdapQuery topQuery) {
		this.topQuery = topQuery;
	}

	@Override
	public DefaultContainerCriteria append(Filter filter) {
		this.filters.add(filter);
		return this;
	}

	DefaultContainerCriteria withType(CriteriaContainerType newType) {
		this.type = newType;
		return this;
	}

	@Override
	public ConditionCriteria and(String attribute) {
		CriteriaContainerType.AND.validateSameType(this.type);
		this.type = CriteriaContainerType.AND;

		return new DefaultConditionCriteria(this, attribute);
	}

	@Override
	public ConditionCriteria or(String attribute) {
		CriteriaContainerType.OR.validateSameType(this.type);
		this.type = CriteriaContainerType.OR;

		return new DefaultConditionCriteria(this, attribute);
	}

	@Override
	public ContainerCriteria and(ContainerCriteria nested) {
		if (this.type == CriteriaContainerType.OR) {
			return new DefaultContainerCriteria(this.topQuery).withType(CriteriaContainerType.AND)
				.append(this.filter())
				.append(nested.filter());
		}
		else {
			this.type = CriteriaContainerType.AND;
			this.filters.add(nested.filter());
			return this;
		}
	}

	@Override
	public ContainerCriteria or(ContainerCriteria nested) {
		if (this.type == CriteriaContainerType.AND) {
			return new DefaultContainerCriteria(this.topQuery).withType(CriteriaContainerType.OR)
				.append(this.filter())
				.append(nested.filter());
		}
		else {
			this.type = CriteriaContainerType.OR;
			this.filters.add(nested.filter());
			return this;
		}
	}

	@Override
	public Filter filter() {
		if (this.filters.size() == 1) {
			// No need to wrap in And/OrFilter if there's just one condition.
			return this.filters.iterator().next();
		}

		return Objects.requireNonNull(this.type).constructFilter().appendAll(this.filters);
	}

	@Override
	public Name base() {
		return this.topQuery.base();
	}

	@Override
	public @Nullable SearchScope searchScope() {
		return this.topQuery.searchScope();
	}

	@Override
	public @Nullable Integer timeLimit() {
		return this.topQuery.timeLimit();
	}

	@Override
	public @Nullable Integer countLimit() {
		return this.topQuery.countLimit();
	}

	@Override
	public String @Nullable [] attributes() {
		return this.topQuery.attributes();
	}

}

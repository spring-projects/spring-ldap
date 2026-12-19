/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.query;

import org.springframework.ldap.filter.EqualsFilter;
import org.springframework.ldap.filter.Filter;
import org.springframework.ldap.filter.GreaterThanOrEqualsFilter;
import org.springframework.ldap.filter.LessThanOrEqualsFilter;
import org.springframework.ldap.filter.LikeFilter;
import org.springframework.ldap.filter.NotFilter;
import org.springframework.ldap.filter.PresentFilter;
import org.springframework.ldap.filter.WhitespaceWildcardsFilter;

/**
 * Default implementation of {@link ConditionCriteria}.
 *
 * @author Mattias Hellborg Arthursson
 * @since 2.0
 */
class DefaultConditionCriteria implements ConditionCriteria {

	private final AppendableContainerCriteria parent;

	private final String attribute;

	private boolean negated = false;

	DefaultConditionCriteria(AppendableContainerCriteria parent, String attribute) {
		this.parent = parent;
		this.attribute = attribute;
	}

	@Override
	public ContainerCriteria is(String value) {
		return appendToParent(new EqualsFilter(this.attribute, value));
	}

	@Override
	public ContainerCriteria is(byte[] value) {
		return appendToParent(new EqualsFilter(this.attribute, value));
	}

	@Override
	public ContainerCriteria gte(String value) {
		return appendToParent(new GreaterThanOrEqualsFilter(this.attribute, value));
	}

	@Override
	public ContainerCriteria lte(String value) {
		return appendToParent(new LessThanOrEqualsFilter(this.attribute, value));
	}

	@Override
	public ContainerCriteria like(String value) {
		return appendToParent(new LikeFilter(this.attribute, value));
	}

	@Override
	public ContainerCriteria whitespaceWildcardsLike(String value) {
		return appendToParent(new WhitespaceWildcardsFilter(this.attribute, value));
	}

	@Override
	public ContainerCriteria isPresent() {
		return appendToParent(new PresentFilter(this.attribute));
	}

	private ContainerCriteria appendToParent(Filter filter) {
		return this.parent.append(negateIfApplicable(filter));
	}

	private Filter negateIfApplicable(Filter myFilter) {
		if (this.negated) {
			return new NotFilter(myFilter);
		}

		return myFilter;
	}

	@Override
	public DefaultConditionCriteria not() {
		this.negated = !this.negated;
		return this;
	}

}

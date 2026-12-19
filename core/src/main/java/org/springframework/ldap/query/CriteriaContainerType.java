/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.query;

import org.jspecify.annotations.Nullable;

import org.springframework.ldap.filter.AndFilter;
import org.springframework.ldap.filter.BinaryLogicalFilter;
import org.springframework.ldap.filter.OrFilter;

/**
 * The type of logical filter used to combine criteria in a container.
 *
 * @author Mattias Hellborg Arthursson
 * @since 2.0
 */
enum CriteriaContainerType {

	AND {
		@Override
		public BinaryLogicalFilter constructFilter() {
			return new AndFilter();
		}
	},
	OR {
		@Override
		public BinaryLogicalFilter constructFilter() {
			return new OrFilter();
		}
	};

	public void validateSameType(@Nullable CriteriaContainerType oldType) {
		if (oldType != null && oldType != this) {
			throw new IllegalStateException(
					String.format("Container type has already been specified as %s, cannot change it to %s",
							oldType.toString(), this.toString()));
		}

	}

	public abstract BinaryLogicalFilter constructFilter();

}

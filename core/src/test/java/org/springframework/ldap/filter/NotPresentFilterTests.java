/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.filter;

import com.gargoylesoftware.base.testing.EqualsTester;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for the {@link NotPresentFilter} class.
 *
 * @author Ulrik Sandberg
 */
public class NotPresentFilterTests {

	@Test
	public void testNotPresentFilter() {
		NotPresentFilter filter = new NotPresentFilter("foo");
		assertThat(filter.encode()).isEqualTo("(!(foo=*))");

		NotFilter notFilter = new NotFilter(new NotPresentFilter("foo"));
		assertThat(notFilter.encode()).isEqualTo("(!(!(foo=*)))");

		AndFilter andFilter = new AndFilter();
		andFilter.and(new NotPresentFilter("foo"));
		andFilter.and(new NotPresentFilter("bar"));
		assertThat(andFilter.encode()).isEqualTo("(&(!(foo=*))(!(bar=*)))");

		andFilter = new AndFilter();
		andFilter.and(new NotPresentFilter("foo"));
		andFilter.and(new NotFilter(new NotPresentFilter("bar")));
		assertThat(andFilter.encode()).isEqualTo("(&(!(foo=*))(!(!(bar=*))))");
	}

	@Test
	public void testEquals() {
		String attribute = "foo";
		NotPresentFilter originalObject = new NotPresentFilter(attribute);
		NotPresentFilter identicalObject = new NotPresentFilter(attribute);
		NotPresentFilter differentObject = new NotPresentFilter("bar");
		NotPresentFilter subclassObject = new NotPresentFilter(attribute) {
		};

		new EqualsTester(originalObject, identicalObject, differentObject, subclassObject);
	}

}

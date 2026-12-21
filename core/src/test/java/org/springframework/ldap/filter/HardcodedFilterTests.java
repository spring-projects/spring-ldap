/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.filter;

import com.gargoylesoftware.base.testing.EqualsTester;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for the {@link HardcodedFilter} class.
 *
 * @author Ulrik Sandberg
 */
public class HardcodedFilterTests {

	@Test
	public void testHardcodedFilter() {
		HardcodedFilter filter = new HardcodedFilter("(foo=a*b)");
		assertThat(filter.encode()).isEqualTo("(foo=a*b)");

		NotFilter notFilter = new NotFilter(new HardcodedFilter("(foo=a*b)"));
		assertThat(notFilter.encode()).isEqualTo("(!(foo=a*b))");

		AndFilter andFilter = new AndFilter();
		andFilter.and(new HardcodedFilter("(foo=a*b)"));
		andFilter.and(new HardcodedFilter("(bar=a*b)"));
		assertThat(andFilter.encode()).isEqualTo("(&(foo=a*b)(bar=a*b))");

		andFilter = new AndFilter();
		andFilter.and(new HardcodedFilter("(foo=a*b)"));
		andFilter.and(new NotFilter(new HardcodedFilter("(bar=a*b)")));
		assertThat(andFilter.encode()).isEqualTo("(&(foo=a*b)(!(bar=a*b)))");
	}

	@Test
	public void testEquals() {
		String attribute = "(foo=a*b)";
		HardcodedFilter originalObject = new HardcodedFilter(attribute);
		HardcodedFilter identicalObject = new HardcodedFilter(attribute);
		HardcodedFilter differentObject = new HardcodedFilter("(bar=a*b)");
		HardcodedFilter subclassObject = new HardcodedFilter(attribute) {
		};

		new EqualsTester(originalObject, identicalObject, differentObject, subclassObject);
	}

}

/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.filter;

import com.gargoylesoftware.base.testing.EqualsTester;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for the {@link PresentFilter} class.
 *
 * @author Ulrik Sandberg
 */
public class PresentFilterTests {

	@Test
	public void testPresentFilter() {
		PresentFilter filter = new PresentFilter("foo");
		assertThat(filter.encode()).isEqualTo("(foo=*)");

		NotFilter notFilter = new NotFilter(new PresentFilter("foo"));
		assertThat(notFilter.encode()).isEqualTo("(!(foo=*))");

		AndFilter andFilter = new AndFilter();
		andFilter.and(new PresentFilter("foo"));
		andFilter.and(new PresentFilter("bar"));
		assertThat(andFilter.encode()).isEqualTo("(&(foo=*)(bar=*))");

		andFilter = new AndFilter();
		andFilter.and(new PresentFilter("foo"));
		andFilter.and(new NotFilter(new PresentFilter("bar")));
		assertThat(andFilter.encode()).isEqualTo("(&(foo=*)(!(bar=*)))");
	}

	@Test
	public void testEquals() {
		String attribute = "foo";
		PresentFilter originalObject = new PresentFilter(attribute);
		PresentFilter identicalObject = new PresentFilter(attribute);
		PresentFilter differentObject = new PresentFilter("bar");
		PresentFilter subclassObject = new PresentFilter(attribute) {
		};

		new EqualsTester(originalObject, identicalObject, differentObject, subclassObject);
	}

}

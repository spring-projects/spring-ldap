/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.filter;

import com.gargoylesoftware.base.testing.EqualsTester;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for the {@link NotFilter} class.
 *
 * @author Mattias Hellborg Arthursson
 */
public class NotFilterTests {

	@Test
	public void testConstructor() {
		EqualsFilter filter = new EqualsFilter("a", "b");
		NotFilter notFilter = new NotFilter(filter);

		assertThat(notFilter.encode()).isEqualTo("(!(a=b))");
	}

	@Test
	public void testEquals() {
		EqualsFilter filter = new EqualsFilter("a", "b");
		NotFilter originalObject = new NotFilter(filter);
		NotFilter identicalObject = new NotFilter(filter);
		NotFilter differentObject = new NotFilter(new EqualsFilter("a", "a"));
		NotFilter subclassObject = new NotFilter(filter) {
		};

		new EqualsTester(originalObject, identicalObject, differentObject, subclassObject);
	}

}

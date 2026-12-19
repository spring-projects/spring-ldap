/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.control;

import java.util.LinkedList;
import java.util.List;

import javax.naming.ldap.PagedResultsControl;

import com.gargoylesoftware.base.testing.EqualsTester;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the PagedResult class. {@link PagedResultsControl}
 *
 * @author Mattias Hellborg Arthursson
 * @author Ulrik Sandberg
 */
public class PagedResultTests {

	@Test
	public void testEquals() throws Exception {
		List expectedList = new LinkedList();
		expectedList.add("dummy");
		List otherList = new LinkedList();
		otherList.add("different");

		PagedResult originalObject = new PagedResult(expectedList, new PagedResultsCookie(null));
		PagedResult identicalObject = new PagedResult(expectedList, new PagedResultsCookie(null));
		PagedResult differentObject = new PagedResult(otherList, new PagedResultsCookie(null));
		PagedResult subclassObject = new PagedResult(expectedList, new PagedResultsCookie(null)) {

		};

		new EqualsTester(originalObject, identicalObject, differentObject, subclassObject);
	}

}

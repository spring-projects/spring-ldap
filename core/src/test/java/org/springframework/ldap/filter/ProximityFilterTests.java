/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.filter;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Moritz Kobel
 */
public class ProximityFilterTests {

	@Test
	public void testEncode() {

		CompareFilter eqq = new ProximityFilter("foo", "*bar(fie)");

		StringBuffer buff = new StringBuffer();
		eqq.encode(buff);

		assertThat(buff.toString()).isEqualTo("(foo~=\\2abar\\28fie\\29)");

	}

}

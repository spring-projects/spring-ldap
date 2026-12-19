/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.core.support;

import javax.naming.directory.SearchResult;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class CountNameClassPairResultCallbackHandlerTests {

	private CountNameClassPairCallbackHandler tested;

	@BeforeEach
	public void setUp() throws Exception {
		this.tested = new CountNameClassPairCallbackHandler();
	}

	@Test
	public void testHandleSearchResult() throws Exception {
		SearchResult dummy = new SearchResult(null, null, null);
		this.tested.handleNameClassPair(dummy);
		this.tested.handleNameClassPair(dummy);
		this.tested.handleNameClassPair(dummy);

		assertThat(this.tested.getNoOfRows()).isEqualTo(3);
	}

}

/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.core;

import java.util.List;

import javax.naming.NameClassPair;
import javax.naming.NamingException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class CollectingNameClassPairCallbackHandlerTests {

	private CollectingNameClassPairCallbackHandler tested;

	private Object expectedResult;

	private NameClassPair expectedNameClassPair;

	@BeforeEach
	public void setUp() throws Exception {
		this.expectedResult = new Object();
		this.expectedNameClassPair = new NameClassPair(null, null);
		this.tested = new CollectingNameClassPairCallbackHandler() {
			public Object getObjectFromNameClassPair(NameClassPair nameClassPair) {
				assertThat(nameClassPair)
					.isSameAs(CollectingNameClassPairCallbackHandlerTests.this.expectedNameClassPair);
				return CollectingNameClassPairCallbackHandlerTests.this.expectedResult;
			}
		};
	}

	@Test
	public void testHandleNameClassPair() throws NamingException {
		this.tested.handleNameClassPair(this.expectedNameClassPair);
		List result = this.tested.getList();
		assertThat(result).hasSize(1);
		assertThat(result.get(0)).isSameAs(this.expectedResult);
	}

}

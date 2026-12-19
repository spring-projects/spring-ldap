/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.control;

import javax.naming.ldap.SortControl;
import javax.naming.ldap.SortResponseControl;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class SortControlExchangeTests {

	@Test
	void withoutResponseWhenResponsePresentThenClearsResponse() {
		SortControlExchange exchange = new SortControlExchange("cn").withResponse(mock(SortResponseControl.class));
		assertThat(exchange.getResponse()).isNotNull();

		ControlExchange<SortControl, SortResponseControl> result = exchange.withoutResponse();

		assertThat(result.getResponse()).isNull();
		assertThat(result.getRequest()).isSameAs(exchange.getRequest());
	}

}

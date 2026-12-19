/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.core;

import javax.naming.Binding;
import javax.naming.NamingException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.mock;

public class ContextMapperCallbackHandlerTests {

	private ContextMapper mapperMock;

	private ContextMapperCallbackHandler tested;

	@BeforeEach
	public void setUp() throws Exception {
		this.mapperMock = mock(ContextMapper.class);
		this.tested = new ContextMapperCallbackHandler(this.mapperMock);
	}

	@Test
	public void testConstructorWithEmptyArgument() {
		assertThatExceptionOfType(IllegalArgumentException.class)
			.isThrownBy(() -> new ContextMapperCallbackHandler(null));
	}

	@Test
	public void testGetObjectFromNameClassPair() throws NamingException {
		Object expectedObject = "object";
		Object expectedResult = "result";
		Binding expectedBinding = new Binding("some name", expectedObject);

		given(this.mapperMock.mapFromContext(expectedObject)).willReturn(expectedResult);
		Object actualResult = this.tested.getObjectFromNameClassPair(expectedBinding);
		assertThat(actualResult).isEqualTo(expectedResult);
	}

	@Test
	public void testGetObjectFromNameClassPairObjectRetrievalException() {
		assertThatExceptionOfType(ObjectRetrievalException.class).isThrownBy(() -> {
			Binding expectedBinding = new Binding("some name", null);
			this.tested.getObjectFromNameClassPair(expectedBinding);
		});
	}

}

/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.core.support;

import javax.naming.Binding;
import javax.naming.NamingException;
import javax.naming.ldap.Control;
import javax.naming.ldap.HasControls;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.ldap.core.ObjectRetrievalException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.mock;

/**
 * @Ulrik Sandberg
 * @author Mattias Hellborg Arthursson
 */
public class ContextMapperCallbackHandlerWithControlsTests {

	private ContextMapperWithControls mapperMock;

	private ContextMapperCallbackHandlerWithControls tested;

	@SuppressWarnings("unchecked")
	@BeforeEach
	public void setUp() throws Exception {
		this.mapperMock = mock(ContextMapperWithControls.class);
		this.tested = new ContextMapperCallbackHandlerWithControls(this.mapperMock);
	}

	@Test
	public void testConstructorWithEmptyArgument() {
		assertThatExceptionOfType(IllegalArgumentException.class)
			.isThrownBy(() -> new ContextMapperCallbackHandlerWithControls<>(null));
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
	public void testGetObjectFromNameClassPairImplementingHasControls() throws NamingException {
		Object expectedObject = "object";
		Object expectedResult = "result";
		MyBindingThatHasControls expectedBinding = new MyBindingThatHasControls("some name", expectedObject);

		given(this.mapperMock.mapFromContextWithControls(expectedObject, expectedBinding)).willReturn(expectedResult);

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

	private static class MyBindingThatHasControls extends Binding implements HasControls {

		private static final long serialVersionUID = 1L;

		MyBindingThatHasControls(String name, Object obj) {
			super(name, obj);
		}

		@Override
		public Control[] getControls() throws NamingException {
			return null;
		}

	}

}

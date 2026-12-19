/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.control;

import javax.naming.ldap.BasicControl;
import javax.naming.ldap.Control;
import javax.naming.ldap.LdapContext;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.mock;

/**
 * Unit tests for how {@link AbstractFallbackRequestAndResponseControlDirContextProcessor}
 * matches a response control to the expected response control class.
 */
class AbstractFallbackRequestAndResponseControlDirContextProcessorTests {

	private final LdapContext ldapContext = mock(LdapContext.class);

	@Test
	void postProcessWhenResponseIsExpectedClassThenHandles() throws Exception {
		RecordingProcessor processor = new RecordingProcessor(BaseControl.class);
		Control response = new BaseControl();
		given(this.ldapContext.getResponseControls()).willReturn(new Control[] { response });
		processor.postProcess(this.ldapContext);
		assertThat(processor.handled).isSameAs(response);
	}

	@Test
	void postProcessWhenResponseIsSubclassOfExpectedClassThenHandles() throws Exception {
		RecordingProcessor processor = new RecordingProcessor(BaseControl.class);
		Control response = new SubControl();
		given(this.ldapContext.getResponseControls()).willReturn(new Control[] { response });
		processor.postProcess(this.ldapContext);
		assertThat(processor.handled).isSameAs(response);
	}

	@Test
	void postProcessWhenResponseIsSuperclassOfExpectedClassThenHandles() throws Exception {
		RecordingProcessor processor = new RecordingProcessor(SubControl.class);
		Control response = new BaseControl();
		given(this.ldapContext.getResponseControls()).willReturn(new Control[] { response });
		processor.postProcess(this.ldapContext);
		assertThat(processor.handled).isSameAs(response);
	}

	@Test
	void postProcessWhenResponseIsUnrelatedClassThenIgnores() throws Exception {
		RecordingProcessor processor = new RecordingProcessor(SubControl.class);
		given(this.ldapContext.getResponseControls()).willReturn(new Control[] { new OtherControl() });
		processor.postProcess(this.ldapContext);
		assertThat(processor.handled).isNull();
	}

	private static final class RecordingProcessor extends AbstractFallbackRequestAndResponseControlDirContextProcessor {

		private Object handled;

		private RecordingProcessor(Class<?> responseControlClass) {
			setResponseControlClass(responseControlClass);
		}

		@Override
		public Control createRequestControl() {
			return null;
		}

		@Override
		protected void handleResponse(Object control) {
			this.handled = control;
		}

	}

	private static class BaseControl extends BasicControl {

		BaseControl() {
			super("1.2.3.4");
		}

	}

	private static final class SubControl extends BaseControl {

	}

	private static final class OtherControl extends BasicControl {

		OtherControl() {
			super("1.2.3.5");
		}

	}

}

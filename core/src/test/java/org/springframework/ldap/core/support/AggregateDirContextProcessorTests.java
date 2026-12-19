/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.core.support;

import javax.naming.NamingException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.ldap.core.DirContextProcessor;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

public class AggregateDirContextProcessorTests {

	private DirContextProcessor processor1Mock;

	private DirContextProcessor processor2Mock;

	private AggregateDirContextProcessor tested;

	@BeforeEach
	public void setUp() throws Exception {
		// Create processor1 mock
		this.processor1Mock = mock(DirContextProcessor.class);

		// Create processor2 mock
		this.processor2Mock = mock(DirContextProcessor.class);

		this.tested = new AggregateDirContextProcessor();
		this.tested.addDirContextProcessor(this.processor1Mock);
		this.tested.addDirContextProcessor(this.processor2Mock);

	}

	@Test
	public void testPreProcess() throws NamingException {
		this.tested.preProcess(null);

		verify(this.processor1Mock).preProcess(null);
		verify(this.processor2Mock).preProcess(null);
	}

	@Test
	public void testPostProcess() throws NamingException {
		this.tested.postProcess(null);

		verify(this.processor1Mock).postProcess(null);
		verify(this.processor2Mock).postProcess(null);
	}

}

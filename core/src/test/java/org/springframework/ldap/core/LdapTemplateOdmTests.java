/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.core;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.ldap.odm.core.ObjectDirectoryMapper;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doCallRealMethod;
import static org.mockito.Mockito.mock;

/**
 * @author Mattias Hellborg Arthursson
 */
public class LdapTemplateOdmTests {

	private LdapTemplate tested;

	private ObjectDirectoryMapper odmMock;

	@BeforeEach
	public void prepareTestedClass() {
		this.tested = mock(LdapTemplate.class);

		doCallRealMethod().when(this.tested).setObjectDirectoryMapper(any(ObjectDirectoryMapper.class));
		this.odmMock = mock(ObjectDirectoryMapper.class);

		this.tested.setObjectDirectoryMapper(this.odmMock);
	}

	@Test
	public void testFindByDn() {

	}

}

/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.core;

import javax.naming.Name;
import javax.naming.directory.DirContext;
import javax.naming.ldap.LdapContext;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.ldap.NameAlreadyBoundException;
import org.springframework.ldap.UncategorizedLdapException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.fail;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.mock;
import static org.mockito.BDDMockito.verify;
import static org.mockito.BDDMockito.willThrow;

/**
 * Unit tests for the rename operations in the LdapTemplate class.
 *
 * @author Ulrik Sandberg
 */
public class LdapTemplateRenameTests {

	private ContextSource contextSourceMock;

	private DirContext dirContextMock;

	private Name oldNameMock;

	private Name newNameMock;

	private LdapTemplate tested;

	@BeforeEach
	public void setUp() throws Exception {
		// Setup ContextSource mock
		this.contextSourceMock = mock(ContextSource.class);

		// Setup LdapContext mock
		this.dirContextMock = mock(LdapContext.class);

		// Setup Name mock for old name
		this.oldNameMock = mock(Name.class);

		// Setup Name mock for new name
		this.newNameMock = mock(Name.class);

		this.tested = new LdapTemplate(this.contextSourceMock);
	}

	private void expectGetReadWriteContext() {
		given(this.contextSourceMock.getReadWriteContext()).willReturn(this.dirContextMock);
	}

	@Test
	public void testRename() throws Exception {
		expectGetReadWriteContext();

		this.tested.rename(this.oldNameMock, this.newNameMock);

		verify(this.dirContextMock).rename(this.oldNameMock, this.newNameMock);
		verify(this.dirContextMock).close();
	}

	@Test
	public void testRename_NameAlreadyBoundException() throws Exception {
		expectGetReadWriteContext();

		javax.naming.NameAlreadyBoundException ne = new javax.naming.NameAlreadyBoundException();
		willThrow(ne).given(this.dirContextMock).rename(this.oldNameMock, this.newNameMock);

		try {
			this.tested.rename(this.oldNameMock, this.newNameMock);
			fail("NameAlreadyBoundException expected");
		}
		catch (NameAlreadyBoundException expected) {
			assertThat(true).isTrue();
		}

		verify(this.dirContextMock).close();
	}

	@Test
	public void testRename_NamingException() throws Exception {
		expectGetReadWriteContext();

		javax.naming.NamingException ne = new javax.naming.NamingException();

		willThrow(ne).given(this.dirContextMock).rename(this.oldNameMock, this.newNameMock);

		try {
			this.tested.rename(this.oldNameMock, this.newNameMock);
			fail("UncategorizedLdapException expected");
		}
		catch (UncategorizedLdapException expected) {
			assertThat(true).isTrue();
		}

		verify(this.dirContextMock).close();
	}

	@Test
	public void testRename_String() throws Exception {
		expectGetReadWriteContext();

		this.tested.rename("o=example.com", "o=somethingelse.com");

		verify(this.dirContextMock).rename("o=example.com", "o=somethingelse.com");
		verify(this.dirContextMock).close();
	}

}

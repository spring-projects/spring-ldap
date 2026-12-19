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
import org.springframework.ldap.support.LdapUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.fail;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.mock;
import static org.mockito.BDDMockito.verify;
import static org.mockito.BDDMockito.willThrow;

/**
 * Unit tests for the rename operations in the LdapTemplate class.
 *
 * @author Josh Cummings
 */
public class DefaultLdapClientRenameTests {

	private ContextSource contextSourceMock;

	private DirContext dirContextMock;

	private final Name oldName = LdapUtils.newLdapName("ou=old");

	private final Name newName = LdapUtils.newLdapName("ou=new");

	private LdapClient tested;

	@BeforeEach
	public void setUp() throws Exception {
		// Setup ContextSource mock
		this.contextSourceMock = mock(ContextSource.class);

		// Setup LdapContext mock
		this.dirContextMock = mock(LdapContext.class);

		this.tested = LdapClient.create(this.contextSourceMock);
	}

	private void expectGetReadWriteContext() {
		given(this.contextSourceMock.getReadWriteContext()).willReturn(this.dirContextMock);
	}

	@Test
	public void testRename() throws Exception {
		expectGetReadWriteContext();

		this.tested.modify(this.oldName).name(this.newName).execute();

		verify(this.dirContextMock).rename(this.oldName, this.newName);
		verify(this.dirContextMock).close();
	}

	@Test
	public void testRename_NameAlreadyBoundException() throws Exception {
		expectGetReadWriteContext();

		javax.naming.NameAlreadyBoundException ne = new javax.naming.NameAlreadyBoundException();
		willThrow(ne).given(this.dirContextMock).rename(this.oldName, this.newName);

		try {
			this.tested.modify(this.oldName).name(this.newName).execute();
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

		willThrow(ne).given(this.dirContextMock).rename(this.oldName, this.newName);

		try {
			this.tested.modify(this.oldName).name(this.newName).execute();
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

		this.tested.modify("o=example.com").name("o=somethingelse.com").execute();

		verify(this.dirContextMock).rename(LdapUtils.newLdapName("o=example.com"),
				LdapUtils.newLdapName("o=somethingelse.com"));
		verify(this.dirContextMock).close();
	}

}

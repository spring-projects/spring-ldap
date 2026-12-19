/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.transaction.compensating.manager;

import javax.naming.directory.DirContext;
import javax.naming.ldap.LdapContext;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.ldap.core.ContextSource;
import org.springframework.ldap.core.DirContextProxy;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.mock;

/**
 * Tests for {@link TransactionAwareContextSourceProxy}.
 *
 * @author Mattias Hellborg Arthursson
 */
public class TransactionAwareContextSourceProxyTests {

	private ContextSource contextSourceMock;

	private TransactionAwareContextSourceProxy tested;

	private LdapContext ldapContextMock;

	private DirContext dirContextMock;

	@BeforeEach
	public void setUp() throws Exception {
		this.contextSourceMock = mock(ContextSource.class);
		this.ldapContextMock = mock(LdapContext.class);
		this.dirContextMock = mock(DirContext.class);

		this.tested = new TransactionAwareContextSourceProxy(this.contextSourceMock);
	}

	@Test
	public void testGetReadWriteContext_LdapContext() {
		given(this.contextSourceMock.getReadWriteContext()).willReturn(this.ldapContextMock);

		DirContext result = this.tested.getReadWriteContext();

		assertThat(result).isNotNull();
		assertThat(result instanceof LdapContext).isTrue();
		assertThat(result instanceof DirContextProxy).isTrue();
	}

	@Test
	public void testGetReadWriteContext_DirContext() {
		given(this.contextSourceMock.getReadWriteContext()).willReturn(this.dirContextMock);

		DirContext result = this.tested.getReadWriteContext();

		assertThat(result).as("Result should not be null").isNotNull();
		assertThat(result instanceof DirContext).isTrue();
		assertThat(result instanceof LdapContext).isFalse();
		assertThat(result instanceof DirContextProxy).isTrue();
	}

	@Test
	public void testGetReadOnlyContext_LdapContext() {
		given(this.contextSourceMock.getReadWriteContext()).willReturn(this.ldapContextMock);

		DirContext result = this.tested.getReadOnlyContext();

		assertThat(result).as("Result should not be null").isNotNull();
		assertThat(result instanceof LdapContext).isTrue();
		assertThat(result instanceof DirContextProxy).isTrue();
	}

}

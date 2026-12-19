/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.transaction.compensating.manager;

import javax.naming.NamingException;
import javax.naming.directory.DirContext;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.ldap.core.ContextSource;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

public class TransactionAwareDirContextInvocationHandlerTests {

	private ContextSource contextSourceMock;

	private DirContext dirContextMock;

	private TransactionAwareDirContextInvocationHandler tested;

	private DirContextHolder holder;

	@BeforeEach
	public void setUp() throws Exception {
		this.dirContextMock = mock(DirContext.class);
		this.contextSourceMock = mock(ContextSource.class);

		this.holder = new DirContextHolder(null, this.dirContextMock);
		this.tested = new TransactionAwareDirContextInvocationHandler(null, null);
	}

	@Test
	public void testDoCloseConnection_NoTransaction() throws NamingException {
		this.tested.doCloseConnection(this.dirContextMock, this.contextSourceMock);

		verify(this.dirContextMock).close();
	}

	@Test
	public void testDoCloseConnection_ActiveTransaction() throws NamingException {
		TransactionSynchronizationManager.bindResource(this.contextSourceMock, this.holder);

		// Context should not be closed.
		verifyNoMoreInteractions(this.dirContextMock);

		this.tested.doCloseConnection(this.dirContextMock, this.contextSourceMock);
	}

	@Test
	public void testDoCloseConnection_NotTransactionalContext() throws NamingException {
		TransactionSynchronizationManager.bindResource(this.contextSourceMock, this.holder);

		DirContext dirContextMock2 = mock(DirContext.class);

		this.tested.doCloseConnection(dirContextMock2, this.contextSourceMock);
		verify(dirContextMock2).close();
	}

}

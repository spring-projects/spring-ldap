/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.pool2;

import javax.naming.Context;
import javax.naming.directory.DirContext;
import javax.naming.ldap.LdapContext;

import org.apache.commons.pool2.KeyedObjectPool;
import org.junit.jupiter.api.BeforeEach;

import org.springframework.ldap.core.ContextSource;
import org.springframework.ldap.pool2.validation.DirContextValidator;

import static org.mockito.Mockito.mock;

/**
 * Contains mocks common to many tests for the connection pool.
 *
 * @author Ulrik Sandberg
 */
public abstract class AbstractPoolTestCase {

	protected Context contextMock;

	protected DirContext dirContextMock;

	protected LdapContext ldapContextMock;

	protected KeyedObjectPool keyedObjectPoolMock;

	protected ContextSource contextSourceMock;

	protected DirContextValidator dirContextValidatorMock;

	@BeforeEach
	public void setUp() throws Exception {
		this.contextMock = mock(Context.class);
		this.dirContextMock = mock(DirContext.class);
		this.ldapContextMock = mock(LdapContext.class);
		this.keyedObjectPoolMock = mock(KeyedObjectPool.class);
		this.contextSourceMock = mock(ContextSource.class);
		this.dirContextValidatorMock = mock(DirContextValidator.class);
	}

}

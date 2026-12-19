/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.transaction.compensating;

import javax.naming.Name;

import org.jspecify.annotations.Nullable;

import org.springframework.ldap.core.LdapOperations;
import org.springframework.transaction.compensating.CompensatingTransactionOperationExecutor;
import org.springframework.transaction.compensating.CompensatingTransactionOperationRecorder;

/**
 * {@link CompensatingTransactionOperationRecorder} to keep track of unbind operations.
 * This class creates {@link UnbindOperationExecutor} objects for rollback.
 *
 * @author Mattias Hellborg Arthursson
 * @since 1.2
 */
public class UnbindOperationRecorder implements CompensatingTransactionOperationRecorder {

	private LdapOperations ldapOperations;

	private TempEntryRenamingStrategy renamingStrategy;

	/**
	 * Constructor.
	 * @param ldapOperations {@link LdapOperations} to use for getting the data prior to
	 * unbinding the entry and to supply to the {@link UnbindOperationExecutor} for
	 * rollback.
	 * @param renamingStrategy the {@link TempEntryRenamingStrategy} to use when
	 * generating DNs for temporary entries.
	 */
	public UnbindOperationRecorder(LdapOperations ldapOperations, TempEntryRenamingStrategy renamingStrategy) {
		this.ldapOperations = ldapOperations;
		this.renamingStrategy = renamingStrategy;
	}

	/*
	 * @see org.springframework.ldap.support.transaction.
	 * CompensatingTransactionOperationRecorder#recordOperation(java.lang.Object[])
	 */
	public CompensatingTransactionOperationExecutor recordOperation(@Nullable Object[] args) {
		Name dn = LdapTransactionUtils.getFirstArgumentAsName(args);
		Name temporaryDn = this.renamingStrategy.getTemporaryName(dn);

		return new UnbindOperationExecutor(this.ldapOperations, dn, temporaryDn);
	}

	LdapOperations getLdapOperations() {
		return this.ldapOperations;
	}

	public TempEntryRenamingStrategy getRenamingStrategy() {
		return this.renamingStrategy;
	}

}

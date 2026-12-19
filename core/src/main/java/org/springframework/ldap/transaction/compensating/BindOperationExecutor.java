/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.transaction.compensating;

import javax.naming.Name;
import javax.naming.directory.Attributes;

import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.ldap.core.LdapOperations;
import org.springframework.transaction.compensating.CompensatingTransactionOperationExecutor;

/**
 * A {@link CompensatingTransactionOperationExecutor} to manage a bind operation. Performs
 * a bind in {@link #performOperation()}, a corresponding unbind in {@link #rollback()},
 * and nothing in {@link #commit()}.
 *
 * @author Mattias Hellborg Arthursson
 * @since 1.2
 */
public class BindOperationExecutor implements CompensatingTransactionOperationExecutor {

	private static Logger log = LoggerFactory.getLogger(BindOperationExecutor.class);

	private LdapOperations ldapOperations;

	private Name dn;

	private @Nullable Object originalObject;

	private @Nullable Attributes originalAttributes;

	/**
	 * Constructor.
	 * @param ldapOperations {@link LdapOperations} to use for performing the rollback
	 * operation.
	 * @param dn DN of the entry to be unbound.
	 * @param originalObject original value sent to the 'object' parameter of the bind
	 * operation.
	 * @param originalAttributes original value sent to the 'attributes' parameter of the
	 * bind operation.
	 */
	public BindOperationExecutor(LdapOperations ldapOperations, Name dn, @Nullable Object originalObject,
			@Nullable Attributes originalAttributes) {
		this.ldapOperations = ldapOperations;
		this.dn = dn;
		this.originalObject = originalObject;
		this.originalAttributes = originalAttributes;
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see org.springframework.ldap.support.transaction.
	 * CompensatingTransactionOperationExecutor#rollback()
	 */
	public void rollback() {
		try {
			this.ldapOperations.unbind(this.dn);
		}
		catch (Exception ex) {
			log.warn("Failed to rollback, dn:" + this.dn.toString(), ex);
		}
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see org.springframework.ldap.support.transaction.
	 * CompensatingTransactionOperationExecutor#commit()
	 */
	public void commit() {
		log.debug("Nothing to do in commit for bind operation");
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see org.springframework.ldap.support.transaction.
	 * CompensatingTransactionOperationExecutor#performOperation()
	 */
	public void performOperation() {
		log.debug("Performing bind operation");
		this.ldapOperations.bind(this.dn, this.originalObject, this.originalAttributes);
	}

	/**
	 * Get the DN. Package private for testing purposes.
	 * @return the target DN.
	 */
	Name getDn() {
		return this.dn;
	}

	/**
	 * Get the LdapOperations. Package private for testing purposes.
	 * @return the LdapOperations.
	 */
	LdapOperations getLdapOperations() {
		return this.ldapOperations;
	}

	@Nullable Attributes getOriginalAttributes() {
		return this.originalAttributes;
	}

	@Nullable Object getOriginalObject() {
		return this.originalObject;
	}

}

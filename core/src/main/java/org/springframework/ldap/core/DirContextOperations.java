/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.core;

import javax.naming.Name;
import javax.naming.directory.DirContext;

import org.springframework.LdapDataEntry;

/**
 * Interface for DirContextAdapter.
 *
 * @author Mattias Hellborg Arthursson
 * @see DirContextAdapter
 */
public interface DirContextOperations extends DirContext, LdapDataEntry, AttributeModificationsAware {

	/**
	 * Gets the update mode. An entry in update mode will keep track of its modifications
	 * so that they can be retrieved using
	 * {@link AttributeModificationsAware#getModificationItems()}. The update mode should
	 * be <code>true</code> for a new entry and <code>true</code> for an existing entry
	 * that is being updated.
	 * @return update mode.
	 */
	boolean isUpdateMode();

	/**
	 * Creates a String array of the names of the attributes which have been changed.
	 *
	 * If this is a new entry, all set entries will be in the list. If this is an updated
	 * entry, only changed and removed entries will be in the array.
	 * @return Array of String
	 */
	String[] getNamesOfModifiedAttributes();

	/**
	 * Update the attributes.This will mean that the getters (
	 * <code>getStringAttribute</code> methods) will return the updated values, and the
	 * modifications will be forgotten (i.e.
	 * {@link AttributeModificationsAware#getModificationItems()} will return an empty
	 * array).
	 */
	void update();

	/**
	 * Set the dn of this entry.
	 * @param dn the dn.
	 */
	void setDn(Name dn);

	/*
	 * (non-Javadoc)
	 *
	 * @see javax.naming.Context#getNameInNamespace()
	 */
	String getNameInNamespace();

	/**
	 * If this instance results from a referral, this method returns the url of the
	 * referred server.
	 * @return The url of the referred server, e.g. <code>ldap://localhost:389</code>, or
	 * the empty string if this is not a referral.
	 * @since 1.3
	 */
	String getReferralUrl();

	/**
	 * Checks whether this instance results from a referral.
	 * @return <code>true</code> if this instance results from a referral,
	 * <code>false</code> otherwise.
	 * @since 1.3
	 */
	boolean isReferral();

}

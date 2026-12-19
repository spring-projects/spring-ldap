/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.core;

import java.util.LinkedList;
import java.util.List;

import javax.naming.NameClassPair;
import javax.naming.NamingException;

/**
 * A NameClassPairCallbackHandler to collect all results in an internal List.
 *
 * @author Mattias Hellborg Arthursson
 * @see LdapTemplate
 */
public abstract class CollectingNameClassPairCallbackHandler<T> implements NameClassPairCallbackHandler {

	private List<T> list = new LinkedList<>();

	/**
	 * Get the assembled list.
	 * @return the list of all assembled objects.
	 */
	public List<T> getList() {
		return this.list;
	}

	/**
	 * Pass on the supplied NameClassPair to
	 * {@link #getObjectFromNameClassPair(NameClassPair)} and add the result to the
	 * internal list.
	 */
	public final void handleNameClassPair(NameClassPair nameClassPair) throws NamingException {
		this.list.add(getObjectFromNameClassPair(nameClassPair));
	}

	/**
	 * Handle a NameClassPair and transform it to an Object of the desired type and with
	 * data from the NameClassPair.
	 * @param nameClassPair a NameClassPair from a search operation.
	 * @return an object constructed from the data in the NameClassPair.
	 * @throws NamingException if an error occurs.
	 */
	public abstract T getObjectFromNameClassPair(NameClassPair nameClassPair) throws NamingException;

}

/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.core;

import javax.naming.NameClassPair;
import javax.naming.directory.Attributes;
import javax.naming.directory.SearchResult;

import org.springframework.ldap.support.LdapUtils;

/**
 * A CollectingNameClassPairCallbackHandler to wrap an {@link AttributesMapper}. That is,
 * the found object is extracted from the {@link Attributes} of each {@link SearchResult},
 * and then passed to the specified {@link AttributesMapper} for translation.
 *
 * @author Mattias Hellborg Arthursson
 * @author Ulrik Sandberg
 * @since 1.2
 */
public class AttributesMapperCallbackHandler<T> extends CollectingNameClassPairCallbackHandler<T> {

	private AttributesMapper<T> mapper;

	/**
	 * Constructs a new instance around the specified {@link AttributesMapper}.
	 * @param mapper the target mapper.
	 */
	public AttributesMapperCallbackHandler(AttributesMapper<T> mapper) {
		this.mapper = mapper;
	}

	/**
	 * Cast the NameClassPair to a SearchResult and pass its attributes to the
	 * {@link AttributesMapper}.
	 * @param nameClassPair a <code> SearchResult</code> instance.
	 * @return the Object returned from the mapper.
	 */
	public T getObjectFromNameClassPair(NameClassPair nameClassPair) {
		if (!(nameClassPair instanceof SearchResult)) {
			throw new IllegalArgumentException("Parameter must be an instance of SearchResult");
		}

		SearchResult searchResult = (SearchResult) nameClassPair;
		Attributes attributes = searchResult.getAttributes();
		try {
			return this.mapper.mapFromAttributes(attributes);
		}
		catch (javax.naming.NamingException ex) {
			throw LdapUtils.convertLdapException(ex);
		}
	}

}

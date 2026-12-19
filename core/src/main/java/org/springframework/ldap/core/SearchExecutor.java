/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.core;

import javax.naming.NamingEnumeration;
import javax.naming.NamingException;
import javax.naming.directory.DirContext;

/**
 * Interface for delegating an actual search operation. The typical implementation of
 * executeSearch would be something like:
 *
 * <pre>
 * SearchExecutor executor = new SearchExecutor(){
 *   public NamingEnumeration executeSearch(DirContext ctx) throws NamingException{
 *	 return ctx.search(dn, filter, searchControls);
 *   }
 * }
 * </pre>
 *
 * @author Mattias Hellborg Arthursson
 * @see org.springframework.ldap.core.LdapTemplate#search(SearchExecutor,
 * NameClassPairCallbackHandler)
 */
public interface SearchExecutor {

	/**
	 * Execute the actual search.
	 * @param ctx the <code>DirContext</code> on which to work.
	 * @return the <code>NamingEnumeration</code> resulting from the search operation.
	 * @throws NamingException if the search results in one.
	 */
	NamingEnumeration executeSearch(DirContext ctx) throws NamingException;

}

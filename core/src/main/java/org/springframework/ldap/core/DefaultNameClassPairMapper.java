/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.core;

import javax.naming.NameClassPair;
import javax.naming.NamingException;

/**
 * The default NameClassPairMapper implementation. This implementation simply takes the
 * Name string from the supplied NameClassPair and returns it as result.
 *
 * @author Mattias Hellborg Arthursson
 *
 */
public class DefaultNameClassPairMapper implements NameClassPairMapper<String> {

	/**
	 * Gets the Name from the supplied NameClassPair and returns it as the result.
	 * @param nameClassPair the NameClassPair to transform.
	 * @return the Name string from the NameClassPair.
	 */
	@Override
	public String mapFromNameClassPair(NameClassPair nameClassPair) throws NamingException {

		return nameClassPair.getName();
	}

}

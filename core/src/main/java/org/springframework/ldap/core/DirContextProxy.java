/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.core;

import javax.naming.directory.DirContext;

/**
 * Helper interface to be able to get hold of the target <code>DirContext</code> from
 * proxies created by <code>ContextSource</code> proxies.
 *
 * @author Mattias Hellborg Arthursson
 * @since 1.2
 */
public interface DirContextProxy {

	/**
	 * Get the target <code>DirContext</code> of the proxy.
	 * @return the target <code>DirContext</code>.
	 */
	DirContext getTargetContext();

}

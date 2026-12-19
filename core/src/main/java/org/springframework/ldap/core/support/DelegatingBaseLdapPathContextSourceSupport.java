/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.core.support;

import javax.naming.ldap.LdapName;

import org.springframework.ldap.core.ContextSource;
import org.springframework.ldap.core.DistinguishedName;

/**
 * Support class to provide {@link BaseLdapPathSource} functionality to ContextSource
 * instances that act as proxies.
 *
 * @author Mattias Hellborg Arthursson
 * @since 2.0
 */
public abstract class DelegatingBaseLdapPathContextSourceSupport implements BaseLdapPathSource {

	/**
	 * Get the target ContextSource.
	 * @return the target ContextSource.
	 */
	protected abstract ContextSource getTarget();

	private BaseLdapPathSource getTargetAsBaseLdapPathSource() {
		try {
			return (BaseLdapPathSource) getTarget();
		}
		catch (ClassCastException ex) {
			throw new UnsupportedOperationException(
					"This operation is not supported on a target ContextSource that does not "
							+ " implement BaseLdapPathContextSource",
					ex);
		}
	}

	@Override
	public final LdapName getBaseLdapName() {
		return getTargetAsBaseLdapPathSource().getBaseLdapName();
	}

	@Override
	public final DistinguishedName getBaseLdapPath() {
		return getTargetAsBaseLdapPathSource().getBaseLdapPath();
	}

	@Override
	public final String getBaseLdapPathAsString() {
		return getTargetAsBaseLdapPathSource().getBaseLdapPathAsString();
	}

}

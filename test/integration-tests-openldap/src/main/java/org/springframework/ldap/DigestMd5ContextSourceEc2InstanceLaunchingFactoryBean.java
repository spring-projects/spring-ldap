/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap;

import org.springframework.ldap.core.support.DigestMd5DirContextAuthenticationStrategy;
import org.springframework.ldap.core.support.LdapContextSource;
import org.springframework.ldap.test.ContextSourceEc2InstanceLaunchingFactoryBean;

/**
 * FactoryBean for testing LDAP TLS connections on an Amazon EC2 image launched by
 * superclass.
 */
public class DigestMd5ContextSourceEc2InstanceLaunchingFactoryBean
		extends ContextSourceEc2InstanceLaunchingFactoryBean {

	protected void setAdditionalContextSourceProperties(LdapContextSource ctx, final String dnsName) {
		DigestMd5DirContextAuthenticationStrategy authenticationStrategy = new DigestMd5DirContextAuthenticationStrategy();

		// authenticationStrategy.setHostnameVerifier(new HostnameVerifier() {
		// public boolean verify(String hostname, SSLSession session) {
		// return hostname.equals(dnsName);
		// }
		// });

		ctx.setAuthenticationStrategy(authenticationStrategy);
		ctx.setPooled(false);
	}

}

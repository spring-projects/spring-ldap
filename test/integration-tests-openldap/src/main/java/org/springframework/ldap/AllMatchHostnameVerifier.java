/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.SSLSession;

/**
 * A {@link HostnameVerifier} that accepts any hostname, for use in tests only.
 *
 * @author Mattias Hellborg Arthursson
 */
public class AllMatchHostnameVerifier implements HostnameVerifier {

	@Override
	public boolean verify(String s, SSLSession sslSession) {
		return true;
	}

}

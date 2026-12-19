/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.itest.control;

import java.util.Arrays;
import java.util.HashSet;

import javax.naming.Name;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ldap.core.ContextMapper;
import org.springframework.ldap.core.DirContextAdapter;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.itest.AbstractLdapTemplateIntegrationTests;
import org.springframework.ldap.itest.NoAdTests;
import org.springframework.ldap.support.LdapUtils;
import org.springframework.test.context.ContextConfiguration;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Provides tests that verify that the server supports certain controls.
 *
 * @author Ulrik Sandberg
 */
@ContextConfiguration(locations = { "/conf/rootContextSourceTestContext.xml" })
public class SupportedControlsITests extends AbstractLdapTemplateIntegrationTests {

	/** must use a context source that has no base set */
	@Autowired
	private LdapTemplate tested;

	private static final String SUPPORTED_CONTROL = "supportedcontrol";

	@Override
	protected Name getRoot() {
		return LdapUtils.newLdapName(base);
	}

	@Test
	@NoAdTests
	public void testExpectedControlsSupported() throws Exception {
		/**
		 * Maps the 'supportedcontrol' attribute to a string array.
		 */
		ContextMapper mapper = new ContextMapper() {

			public Object mapFromContext(Object ctx) {
				DirContextAdapter adapter = (DirContextAdapter) ctx;
				return adapter.getStringAttributes(SUPPORTED_CONTROL);
			}

		};

		String[] controls = (String[]) this.tested.lookup("", new String[] { SUPPORTED_CONTROL }, mapper);
		System.out.println(Arrays.toString(controls));

		HashSet<String> controlsSet = new HashSet<>(Arrays.asList(controls));

		assertThat(controlsSet.contains("1.3.6.1.4.1.4203.1.10.1")).as("Entry Change Notification LDAPv3 control,")
			.isTrue();
		assertThat(controlsSet.contains("1.3.6.1.4.1.4203.1.10.1")).as("Subentries Control,").isTrue();
		assertThat(controlsSet.contains("2.16.840.1.113730.3.4.2")).as("Manage DSA IT LDAPv3 control,").isTrue();
	}

}

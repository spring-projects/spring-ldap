/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.itest.core;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ldap.core.DistinguishedName;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for {@link org.springframework.ldap.core.DistinguishedNameEditor}.
 *
 * @author Mattias Hellborg Arthursson
 */
@ExtendWith(SpringExtension.class)
@ContextConfiguration(locations = { "/conf/distinguishedNameEditorTestContext.xml" })
public class DistinguishedNameEditorITests {

	@Autowired
	private DummyDistinguishedNameConsumer distinguishedNameConsumer;

	@Test
	public void testDistinguishedNameEditor() throws Exception {
		assertThat(this.distinguishedNameConsumer).isNotNull();
		DistinguishedName name = this.distinguishedNameConsumer.getDistinguishedName();
		assertThat(name).isEqualTo(new DistinguishedName("dc=jayway, dc=se"));
	}

}

/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.odm.test;

import java.io.IOException;

import jdepend.framework.JDepend;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class JDependTests {

	private JDepend jdepend;

	@BeforeEach
	public void setUp() throws IOException {
		this.jdepend = new JDepend();
		this.jdepend.addDirectory("build/classes/java/main");
	}

	@Test
	public void testAllPackages() {
		this.jdepend.analyze();
		assertThat(this.jdepend.containsCycles()).isFalse();
	}

}

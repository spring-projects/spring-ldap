/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.security.convention.versions;


import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class TransitiveDependencyLookupUtilsTests {

	@Test
	public void lookupJwtVersionWhen93Then961() {
		String s = TransitiveDependencyLookupUtils.lookupJwtVersion("9.3");
		assertThat(s).isEqualTo("9.6.1");
	}
}

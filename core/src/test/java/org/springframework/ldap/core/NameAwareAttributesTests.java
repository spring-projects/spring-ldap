/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.core;

import java.util.List;
import java.util.stream.StreamSupport;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class NameAwareAttributesTests {

	// gh-548
	@Test
	public void removeWhenDifferentCaseThenRemoves() {
		NameAwareAttributes attributes = new NameAwareAttributes();
		attributes.put("myID", "value");
		attributes.put("myOtherID", "othervalue");
		assertThat(attributes.size()).isEqualTo(2);
		assertThat(attributes.get("myid").get()).isEqualTo("value");
		assertThat(attributes.get("myID").get()).isEqualTo("value");

		attributes.remove("myid");
		assertThat(attributes.get("myID")).isNull();
		assertThat(attributes.size()).isEqualTo(1);

		attributes.remove("myOtherID");
		assertThat(attributes.size()).isEqualTo(0);
	}

	@Test
	public void iteratorWhenAttributesThenIterates() {
		NameAwareAttributes attributes = new NameAwareAttributes();
		attributes.put("myID", "value");
		attributes.put("myOtherID", "othervalue");
		List<String> ids = StreamSupport.stream(attributes.spliterator(), false)
			.map(NameAwareAttribute::getID)
			.toList();
		assertThat(ids).containsOnly("myID", "myOtherID");
	}

}

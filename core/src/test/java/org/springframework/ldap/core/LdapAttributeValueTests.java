/*
 * Copyright 2006-present the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.springframework.ldap.core;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import javax.naming.NamingException;
import javax.naming.directory.Attribute;
import javax.naming.directory.BasicAttribute;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests that {@link LdapAttribute} keeps and compares values the way
 * {@link BasicAttribute} does, however many values it has.
 */
public class LdapAttributeValueTests {

	private static List<Object> valuesOf(Attribute attribute) throws NamingException {
		List<Object> values = new ArrayList<>();
		for (int i = 0; i < attribute.size(); i++) {
			Object value = attribute.get(i);
			values.add((value instanceof byte[] bytes) ? "bytes:" + new String(bytes) : value);
		}
		return values;
	}

	private static String outcome(java.util.concurrent.Callable<Object> operation) {
		try {
			Object result = operation.call();
			return (result instanceof byte[] bytes) ? "bytes:" + new String(bytes) : String.valueOf(result);
		}
		catch (Exception ex) {
			return ex.getClass().getName();
		}
	}

	@Test
	void duplicateStringIsIgnoredWhetherOrNotThereAreManyValues() {
		LdapAttribute attribute = new LdapAttribute("member");
		for (int i = 0; i < 100; i++) {
			assertThat(attribute.add("u" + i)).isTrue();
		}
		for (int i = 0; i < 100; i++) {
			assertThat(attribute.add("u" + i)).isFalse();
		}
		assertThat(attribute.size()).isEqualTo(100);
	}

	@Test
	void orderedAttributeKeepsDuplicates() {
		LdapAttribute attribute = new LdapAttribute("member", true);
		for (int i = 0; i < 100; i++) {
			attribute.add("same");
		}
		assertThat(attribute.size()).isEqualTo(100);
	}

	@Test
	void behavesLikeBasicAttributeUnderRandomOperations() throws Exception {
		for (long seed = 0; seed < 40; seed++) {
			Random random = new Random(seed);
			LdapAttribute actual = new LdapAttribute("cn");
			BasicAttribute expected = new BasicAttribute("cn");
			for (int step = 0; step < 600; step++) {
				// a small pool, so that duplicates are common and sizes pass the
				// threshold
				String pooled = "v" + random.nextInt((random.nextInt(10) == 0) ? 200 : 60);
				int operation = random.nextInt(100);
				java.util.concurrent.Callable<Object> onActual;
				java.util.concurrent.Callable<Object> onExpected;
				if (operation < 70) {
					onActual = () -> actual.add(pooled);
					onExpected = () -> expected.add(pooled);
				}
				else if (operation < 74) {
					byte[] bytes = pooled.getBytes();
					onActual = () -> actual.add(bytes.clone());
					onExpected = () -> expected.add(bytes.clone());
				}
				else if (operation < 77) {
					URI uri = URI.create("https://example.com/" + pooled);
					onActual = () -> actual.add(uri);
					onExpected = () -> expected.add(uri);
				}
				else if (operation < 79) {
					onActual = () -> actual.add(null);
					onExpected = () -> expected.add(null);
				}
				else if (operation < 90) {
					onActual = () -> actual.remove((Object) pooled);
					onExpected = () -> expected.remove((Object) pooled);
				}
				else if (operation < 94) {
					int ix = random.nextInt(Math.max(1, expected.size()));
					onActual = () -> actual.remove(ix);
					onExpected = () -> expected.remove(ix);
				}
				else if (operation < 97) {
					int ix = random.nextInt(Math.max(1, expected.size() + 1));
					onActual = () -> {
						actual.add(ix, pooled);
						return null;
					};
					onExpected = () -> {
						expected.add(ix, pooled);
						return null;
					};
				}
				else if (operation < 98) {
					onActual = () -> {
						actual.clear();
						return null;
					};
					onExpected = () -> {
						expected.clear();
						return null;
					};
				}
				else {
					onActual = () -> actual.contains((Object) pooled);
					onExpected = () -> expected.contains((Object) pooled);
				}
				assertThat(outcome(onActual)).as("seed %d step %d operation %d", seed, step, operation)
					.isEqualTo(outcome(onExpected));
				assertThat(valuesOf(actual)).as("seed %d step %d", seed, step).isEqualTo(valuesOf(expected));
			}
		}
	}

	@Test
	void cloneDoesNotShareItsValuesWithTheOriginal() throws Exception {
		LdapAttribute original = new LdapAttribute("member");
		for (int i = 0; i < 100; i++) {
			original.add("u" + i);
		}
		LdapAttribute clone = (LdapAttribute) original.clone();

		assertThat(clone.add("u0")).isFalse();
		assertThat(clone.add("extra")).isTrue();
		assertThat(original.contains((Object) "extra")).isFalse();
		assertThat(original.add("extra")).isTrue();
		assertThat(original.size()).isEqualTo(101);
		assertThat(clone.size()).isEqualTo(101);
	}

	@Test
	void serializedAttributeStillIgnoresDuplicates() throws Exception {
		LdapAttribute attribute = new LdapAttribute("member");
		for (int i = 0; i < 100; i++) {
			attribute.add("u" + i);
		}
		ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
			out.writeObject(attribute);
		}
		LdapAttribute copy;
		try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
			copy = (LdapAttribute) in.readObject();
		}

		assertThat(copy.add("u5")).isFalse();
		assertThat(copy.add("new")).isTrue();
		assertThat(copy.size()).isEqualTo(101);
	}

	@Test
	@Timeout(10)
	void addingManyValuesDoesNotTakeTimeProportionalToTheSquareOfTheirNumber() {
		LdapAttribute attribute = new LdapAttribute("member");
		for (int i = 0; i < 200_000; i++) {
			attribute.add("user" + i);
		}
		assertThat(attribute.size()).isEqualTo(200_000);
	}

}

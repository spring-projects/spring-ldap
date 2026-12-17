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

package org.springframework.ldap.ldif;

import java.net.URI;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.ldap.core.LdapAttribute;
import org.springframework.ldap.ldif.support.DefaultAttributeValidationPolicy;
import org.springframework.ldap.support.LdapEncoder;
import org.springframework.util.StringUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.fail;
import static org.awaitility.Awaitility.await;

/**
 * Parses a preselected set of attributes to test the full spectrum of functionality
 * expected of an attribute parser. Attributes are validated to ensure they conform to the
 * requirements for attribute values prescribed in RFC2849.
 *
 * @author Keith Barlow
 *
 */
@SuppressWarnings("deprecation")
public class DefaultAttributeValidationPolicyTests {

	private static Logger log = LoggerFactory.getLogger(DefaultAttributeValidationPolicyTests.class);

	private static DefaultAttributeValidationPolicy policy = new DefaultAttributeValidationPolicy();

	// large enough that the depth of the url expressions never masks their running
	// time
	private static final long STACK_SIZE_BYTES = 256L * 1024 * 1024;

	private enum AttributeType {

		STRING, BASE64, URL, UTF8, REJECTED

	}

	private String line;

	private String id;

	private String options;

	private String value;

	private AttributeType type;

	private List<String> exceptions = Arrays
		.asList(new String[] { "description: :A big sailing fan.", "cn;lang-ja:: 5bCP56yg5Y6fIO.ODreODieODi+ODvA==",
				"url:< https://java.sun.com/j2se/1.3/docs/guide/collections/designfaq.html#28" });

	/**
	 * The data set to parse.
	 * @return
	 */
	public static Collection<Object[]> data() {
		return Arrays.asList(new Object[][] {
				// Format: line, id, options, value, type

				// String
				{ "cn: Keith Barlow", "cn", "", "Keith Barlow", AttributeType.STRING },
				{ "sn: Jensen", "sn", "", "Jensen", AttributeType.STRING },
				{ "cn: Barbara J Jensen", "cn", "", "Barbara J Jensen", AttributeType.STRING },
				{ "telephonenumber: +1 408 555 1212", "telephonenumber", "", "+1 408 555 1212", AttributeType.STRING },
				{ "description: A big sailing fan.", "description", "", "A big sailing fan.", AttributeType.STRING },
				{ "title;lang-en;phonetic: Sales, Director", "title", ";lang-en;phonetic", "Sales, Director",
						AttributeType.STRING },
				{ "mail: rogasawara@airius.co.jp", "mail", "", "rogasawara@airius.co.jp", AttributeType.STRING },
				{ "description: A big sailing fan.", "description", "", "A big sailing fan.", AttributeType.STRING },
				{ "description: :A big sailing fan.", "description", "", ":A big sailing fan.", AttributeType.STRING },

				// Base64
				{ "xml:: PD94bWwgdmVyc2lvbj0iMS4wIiBlbmNvZGluZz0iVVRGLTgiPz4=", "xml", "",
						"PD94bWwgdmVyc2lvbj0iMS4wIiBlbmNvZGluZz0iVVRGLTgiPz4=", AttributeType.BASE64 },
				{ "ou;lang-ja;phonetic:: 44GI44GE44GO44KH44GG44G2", "ou", ";lang-ja;phonetic",
						"44GI44GE44GO44KH44GG44G2", AttributeType.BASE64 },
				{ "dn:: dWlkPXJvZ2FzYXdhcmEsb3U95Za25qWt6YOoLG89QWlyaXVz", "dn", "",
						"dWlkPXJvZ2FzYXdhcmEsb3U95Za25qWt6YOoLG89QWlyaXVz", AttributeType.BASE64 },
				{ "cn;lang-ja:: 5bCP56yg5Y6fIOODreODieODi+ODvA==", "cn", ";lang-ja", "5bCP56yg5Y6fIOODreODieODi+ODvA==",
						AttributeType.BASE64 },
				{ "cn;lang-ja:: 5bCP56yg5Y6fIO.ODreODieODi+ODvA==", "cn", ";lang-ja",
						"5bCP56yg5Y6fIO.ODreODieODi+ODvA==", AttributeType.BASE64 },

				// Url
				{ "url:< https://www.oracle.com/", "url", "", "https://www.oracle.com/", AttributeType.URL },
				{ "url:< https://java.sun.com/j2se/1.3/docs/guide/collections/designfaq.html", "url", "",
						"https://java.sun.com/j2se/1.3/docs/guide/collections/designfaq.html", AttributeType.URL },
				{ "url:< ftp://kbarlow:test@ftp.is.co.za/rfc/rfc1808.txt", "url", "",
						"ftp://kbarlow:test@ftp.is.co.za/rfc/rfc1808.txt", AttributeType.URL },
				{ "url;option:< ftp://ftp.is.co.za:2100/rfc/rfc1808.txt;type=a", "url", ";option",
						"ftp://ftp.is.co.za:2100/rfc/rfc1808.txt;type=a", AttributeType.URL },
				{ "url:< telnet://kbarlow@melvyl.ucop.edu/", "url", "", "telnet://kbarlow@melvyl.ucop.edu/",
						AttributeType.URL },
				{ "url;option1;option2:< telnet://kbarlow:test@melvyl.ucop.edu/", "url", ";option1;option2",
						"telnet://kbarlow:test@melvyl.ucop.edu/", AttributeType.URL },
				{ "url:< gopher://spinaltap.micro.umn.edu/00/Weather/California/Los%20Angeles", "url", "",
						"gopher://spinaltap.micro.umn.edu/00/Weather/California/Los%20Angeles", AttributeType.URL },
				{ "url:< file:///usr/local/directory/photos/fiona.jpg", "url", "",
						"file:///usr/local/directory/photos/fiona.jpg", AttributeType.URL },
				{ "url:< mailto:java-net@java.sun.com", "url", "", "mailto:java-net@java.sun.com", AttributeType.URL },
				{ "url:< news:comp.infosystems.www.servers.unix", "url", "", "news:comp.infosystems.www.servers.unix",
						AttributeType.URL },
				{ "url:< prospero://host.dom:1525//pros/name;key=value", "url", "",
						"prospero://host.dom:1525//pros/name;key=value", AttributeType.URL },
				{ "url:< nntp://news.cs.hut.fi/alt.html/239157", "url", "", "nntp://news.cs.hut.fi/alt.html/239157",
						AttributeType.URL },
				{ "url:< wais://vega.lib.ncsu.edu/alawon.src?nren", "url", "",
						"wais://vega.lib.ncsu.edu/alawon.src?nren", AttributeType.URL },
				{ "url:< https://java.sun.com/j2se/1.3/docs/guide/collections/designfaq.html#28", "url", "",
						"https://java.sun.com/j2se/1.3/docs/guide/collections/designfaq.html#28", AttributeType.URL },

				// Url, host and path
				{ "url:< http://my-host.example.com:8080/a/b?c=d", "url", "", "http://my-host.example.com:8080/a/b?c=d",
						AttributeType.URL },
				{ "url:< file://localhost/etc/hosts", "url", "", "file://localhost/etc/hosts", AttributeType.URL },

				// Attribute named by an OID
				{ "2.5.4.3;lang-en: Keith Barlow", "2.5.4.3", ";lang-en", "Keith Barlow", AttributeType.STRING },
				{ "2.5.4.3:: S2VpdGg=", "2.5.4.3", "", "S2VpdGg=", AttributeType.BASE64 },

				// Malformed lines that must be rejected without backtracking for long
				{ repeat("a", 20000), "", "", "", AttributeType.REJECTED },
				{ repeat("1", 10000), "", "", "", AttributeType.REJECTED },
				{ "jpegPhoto:< file://" + repeat("aaa.", 24) + "aaa/x~", "", "", "", AttributeType.REJECTED },
				{ "url:< http://host/" + repeat("a", 20000) + "~", "", "", "", AttributeType.REJECTED },
				{ "url:< ftp://host/" + repeat("a", 20000) + "~", "", "", "", AttributeType.REJECTED },
				{ "url:< ftp://" + repeat("a:", 10000) + "~", "", "", "", AttributeType.REJECTED },
				{ "company:" + repeat(" ", 40000) + "\u20ac", "", "", "", AttributeType.REJECTED },

				// UTF8
				{ "company: Østfold Akershus", "company", "", "Østfold Akershus", AttributeType.STRING }

		});
	}

	/**
	 * DefaultAttributeValidationPolicyTests: Parameterized constructor.
	 * @param line The attribute to parse.
	 * @param id The ID portion of the attribute expected on successful parsing.
	 * @param options The Options expected on successful parsing.
	 * @param value The value expected from successful parsing.
	 * @param type The attribute type: one of enum AttributeType.
	 */
	public void initDefaultAttributeValidationPolicyTests(String line, String id, String options, String value,
			AttributeType type) {
		this.line = line;
		this.id = id;
		this.options = options;
		this.value = value;
		this.type = type;
	}

	/**
	 * The test case: parses passed in parameters and validates the outcome against the
	 * expected results.
	 */
	@MethodSource("data")
	@ParameterizedTest
	public void parseAttribute(String line, String id, String options, String value, AttributeType type) {
		initDefaultAttributeValidationPolicyTests(line, id, options, value, type);
		if (this.type == AttributeType.REJECTED) {
			assertRejectedQuickly();
			return;
		}
		try {
			LdapAttribute attribute = (LdapAttribute) policy.parse(this.line);

			assertThat(this.id.equalsIgnoreCase(attribute.getID()))
				.as("IDs do not match: [expected: " + attribute.getID() + ", obtained: " + this.id + "]")
				.isTrue();

			String[] expected = !StringUtils.hasLength(this.options) ? new String[] {}
					: this.options.replaceFirst(";", "").split(";");
			Arrays.sort(expected);
			String[] obtained = attribute.getOptions().toArray(new String[] {});
			Arrays.sort(obtained);
			assertThat(obtained).as("Options do not match: ").isEqualTo(expected);

			switch (this.type) {
				case STRING:
					assertThat(attribute.get() instanceof String).as("Value is not a string.").isTrue();
					assertThat(attribute.get()).as("Values do not match: ").isEqualTo(this.value);
					break;

				case BASE64:
					byte[] bytes = LdapEncoder.parseBase64Binary(this.value);
					assertThat(attribute.get() instanceof byte[]).as("Value is not a byte[].").isTrue();
					assertThat((byte[]) attribute.get()).as("Values do not match: ").isEqualTo(bytes);
					break;

				case URL:
					URI url = new URI(this.value);
					assertThat(attribute.get() instanceof URI).as("Value is not a URL.").isTrue();
					assertThat(attribute.get()).as("Values do not match: ").isEqualTo(url);
					break;

				case UTF8:
					assertThat(attribute.get() instanceof String).as("Value is not a UTF8.").isTrue();
					assertThat(attribute.get()).as("Values do not match: ").isEqualTo(this.value);
					break;
			}

			log.info("Success!");

		}
		catch (Exception ex) {
			if (!this.exceptions.contains(this.line)) {
				fail("Exception thrown: " + ex.getClass().getSimpleName() + " (message: " + ex.getMessage() + ")");
			}
		}
	}

	private void assertRejectedQuickly() {
		await().atMost(1, TimeUnit.SECONDS).pollDelay(0, TimeUnit.MILLISECONDS).pollThread((runnable) -> {
			Thread thread = new Thread(null, runnable, "attribute-validation", STACK_SIZE_BYTES);
			thread.setDaemon(true);
			return thread;
		})
			.untilAsserted(() -> assertThatExceptionOfType(InvalidAttributeFormatException.class)
				.isThrownBy(() -> policy.parse(this.line)));
	}

	private static String repeat(String value, int times) {
		return String.join("", Collections.nCopies(times, value));
	}

	/**
	 * Tests the limit on the length of attributes that are not Base64.
	 */
	@Nested
	class MaxLength {

		private final DefaultAttributeValidationPolicy policy = new DefaultAttributeValidationPolicy();

		@Test
		void parseWhenLongerThanDefaultMaxLengthThenRejected() {
			int length = DefaultAttributeValidationPolicy.DEFAULT_MAX_NON_BASE64_ATTRIBUTE_LENGTH;
			assertThatExceptionOfType(InvalidAttributeFormatException.class)
				.isThrownBy(() -> this.policy.parse("description: " + repeat("a", length)));
			assertThatExceptionOfType(InvalidAttributeFormatException.class)
				.isThrownBy(() -> this.policy.parse("url:< http://host/" + repeat("a", length)));
		}

		@Test
		void parseWhenWithinDefaultMaxLengthThenAccepted() throws Exception {
			String value = repeat("a", DefaultAttributeValidationPolicy.DEFAULT_MAX_NON_BASE64_ATTRIBUTE_LENGTH
					- "description: ".length());
			assertThat(this.policy.parse("description: " + value).get(0)).isEqualTo(value);
		}

		@Test
		void parseWhenBase64LongerThanMaxLengthThenAccepted() {
			String value = repeat("QUJD", DefaultAttributeValidationPolicy.DEFAULT_MAX_NON_BASE64_ATTRIBUTE_LENGTH);
			assertThat(this.policy.parse("jpegPhoto:: " + value)).isNotNull();
		}

		@Test
		void parseWhenMaxLengthSetThenApplied() {
			this.policy.setMaxNonBase64AttributeLength(20);
			assertThat(this.policy.parse("cn: Keith")).isNotNull();
			assertThatExceptionOfType(InvalidAttributeFormatException.class)
				.isThrownBy(() -> this.policy.parse("cn: " + repeat("a", 20)));
		}

		@Test
		void parseWhenMaxLengthRaisedThenLongerAccepted() {
			this.policy.setMaxNonBase64AttributeLength(Integer.MAX_VALUE);
			assertThat(this.policy.parse("description: "
					+ repeat("a", DefaultAttributeValidationPolicy.DEFAULT_MAX_NON_BASE64_ATTRIBUTE_LENGTH)))
				.isNotNull();
		}

		@Test
		void setMaxNonBase64AttributeLengthWhenNotPositiveThenException() {
			assertThatIllegalArgumentException().isThrownBy(() -> this.policy.setMaxNonBase64AttributeLength(0));
		}

	}

	/**
	 * Tests that long urls neither take the stack down with them nor fail to parse. Runs
	 * on the default stack, which is where the depth of the url expressions shows.
	 */
	@Nested
	class LongUrl {

		private static final String[] PREFIXES = { "x:", "mailto:", "gopher://host/1", "wais://host/",
				"prospero://host/" };

		private final DefaultAttributeValidationPolicy policy = new DefaultAttributeValidationPolicy();

		@Test
		void parseWhenLongThenAccepted() throws Exception {
			for (String prefix : PREFIXES) {
				String url = prefix + String.join("", Collections.nCopies(10000, "a"));
				assertThat(this.policy.parse("url:< " + url).get().toString()).isEqualTo(url);
			}
		}

		@Test
		void parseWhenLongAndMalformedThenRejected() {
			for (String prefix : PREFIXES) {
				String url = prefix + String.join("", Collections.nCopies(10000, "a")) + "\u0001";
				assertThatExceptionOfType(InvalidAttributeFormatException.class)
					.isThrownBy(() -> this.policy.parse("url:< " + url));
			}
		}

		@Test
		void parseWhenManyHostLabelsThenAccepted() throws Exception {
			String url = "http://" + String.join("", Collections.nCopies(10000, "a.")) + "com";
			assertThat(this.policy.parse("url:< " + url).get().toString()).isEqualTo(url);
		}

	}

}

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

package org.springframework.ldap.ldif.support;

import javax.naming.directory.Attribute;

/**
 * Interface defining the required methods for AttributeValidationPolicies.
 *
 * @author Keith Barlow
 * @deprecated in favor of {@link org.springframework.ldap.ldif.parser.StrictLdifParser},
 * which does not need it
 */
@Deprecated(since = "4.0.8")
public interface AttributeValidationPolicy {

	/**
	 * Validates attribute contained in the buffer and returns an LdapAttribute.
	 * @param buffer Buffer containing the line parsed from the resource.
	 * @return LdapAttribute representing the attribute parsed.
	 */
	Attribute parse(String buffer);

}

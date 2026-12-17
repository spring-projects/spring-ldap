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

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import javax.naming.directory.BasicAttribute;

import org.jspecify.annotations.Nullable;

/**
 * Extends {@link javax.naming.directory.BasicAttribute} to add support for options as
 * defined in RFC2849.
 * <p>
 * While uncommon, options can be used to specify additional descriptors for the
 * attribute. Options are backed by a {@link java.util.HashSet} of
 * {@link java.lang.String}.
 *
 * @author Keith Barlow
 *
 */
public class LdapAttribute extends BasicAttribute {

	private static final long serialVersionUID = -5263905906016179429L;

	/**
	 * Holds the attributes options.
	 */
	protected Set<String> options = new HashSet<>();

	/**
	 * The number of values from which an unordered attribute keeps a hash of its values
	 * to tell whether a value is already present, instead of comparing it to each of
	 * them.
	 */
	private static final int VALUE_INDEX_THRESHOLD = 32;

	/**
	 * The {@link String} values of this attribute, kept so that adding a value to an
	 * attribute that already has many of them does not take time proportional to the
	 * number it has. Only an unordered attribute whose values are all strings has one,
	 * and only once it has {@link #VALUE_INDEX_THRESHOLD} values.
	 */
	private transient @Nullable Set<String> valueIndex;

	/**
	 * Set once a value that is not a {@link String} has been added, in which case the
	 * values are compared as {@link BasicAttribute} does, until they are cleared.
	 */
	private transient boolean valueIndexUnsupported;

	/**
	 * Creates an unordered attribute with the specified ID.
	 * @param id {@link java.lang.String} ID of the attribute.
	 */
	public LdapAttribute(String id) {
		super(id);
	}

	/**
	 * Creates an unordered attribute with the specified ID and value.
	 * @param id {@link java.lang.String} ID of the attribute.
	 * @param value Attribute value.
	 */
	public LdapAttribute(String id, Object value) {
		super(id, value);
	}

	/**
	 * Creates an unordered attribute with the specified ID, value, and options.
	 * @param id {@link java.lang.String} ID of the attribute.
	 * @param value Attribute value.
	 * @param options {@link java.util.Collection} of {@link java.lang.String} attribute
	 * options.
	 */
	public LdapAttribute(String id, Object value, Collection<String> options) {
		super(id, value);
		this.options.addAll(options);
	}

	/**
	 * Creates an attribute with the specified ID whose values may be ordered.
	 * @param id {@link java.lang.String} ID of the attribute.
	 * @param ordered boolean indicating whether or not the attributes values are ordered.
	 */
	public LdapAttribute(String id, boolean ordered) {
		super(id, ordered);
	}

	/**
	 * Creates an attribute with the specified ID and options whose values may be ordered.
	 * @param id {@link java.lang.String} ID of the attribute.
	 * @param options {@link java.util.Collection} of {@link java.lang.String} attribute
	 * options.
	 * @param ordered boolean indicating whether or not the attributes values are ordered.
	 */
	public LdapAttribute(String id, Collection<String> options, boolean ordered) {
		super(id, ordered);
		this.options.addAll(options);
	}

	/**
	 * Creates an attribute with the specified ID and value whose values may be ordered.
	 * @param id {@link java.lang.String} ID of the attribute.
	 * @param value Attribute value.
	 * @param ordered boolean indicating whether or not the attributes values are ordered.
	 */
	public LdapAttribute(String id, Object value, boolean ordered) {
		super(id, value, ordered);
	}

	/**
	 * Creates an attribute with the specified ID, value, and options whose values may be
	 * ordered.
	 * @param id {@link java.lang.String} ID of the attribute.
	 * @param value Attribute value.
	 * @param options {@link java.util.Collection} of {@link java.lang.String} attribute
	 * options.
	 * @param ordered boolean indicating whether or not the attributes values are ordered.
	 */
	public LdapAttribute(String id, Object value, Collection<String> options, boolean ordered) {
		super(id, value, ordered);
		this.options.addAll(options);
	}

	/**
	 * Get options.
	 * @return returns a {@link java.util.Set} of {@link java.lang.String}
	 */
	public Set<String> getOptions() {
		return this.options;
	}

	/**
	 * Set options.
	 * @param options {@link java.util.Set} of {@link java.lang.String}
	 */
	public void setOptions(Set<String> options) {
		this.options = options;
	}

	/**
	 * Add an option.
	 * @param option {@link java.lang.String} option.
	 * @return boolean indication successful addition of option.
	 */
	public boolean addOption(String option) {
		return this.options.add(option);
	}

	/**
	 * Add all values in the collection to the options.
	 * @param options {@link java.util.Collection} of {@link java.lang.String} values.
	 * @return boolean indication successful addition of options.
	 */
	public boolean addAllOptions(Collection<String> options) {
		return this.options.addAll(options);
	}

	/**
	 * Clears all stored options.
	 */
	public void clearOptions() {
		this.options.clear();
	}

	/**
	 * Checks for existence of a particular option on the set.
	 * @param option {@link java.lang.String} option.
	 * @return boolean indicating result.
	 */
	public boolean contains(String option) {
		return this.options.contains(option);
	}

	/**
	 * Checks for existence of a series of options on the set.
	 * @param options {@link java.util.Collection} of {@link java.lang.String} options.
	 * @return boolean indicating result.
	 */
	public boolean containsAll(Collection<String> options) {
		return this.options.containsAll(options);
	}

	/**
	 * Tests for the presence of options.
	 * @return boolean indicating result.
	 */
	public boolean hasOptions() {
		return !this.options.isEmpty();
	}

	/**
	 * Removes an option from the the set.
	 * @param option {@link java.lang.String} option.
	 * @return boolean indicating successful removal of option.
	 */
	public boolean removeOption(String option) {
		return this.options.remove(option);
	}

	/**
	 * Removes all options listed in the supplied set.
	 * @param options {@link java.util.Collection} of {@link java.lang.String} options.
	 * @return boolean indicating successful removal of options.
	 */
	public boolean removeAllOptions(Collection<String> options) {
		return this.options.removeAll(options);
	}

	/**
	 * Removes any options not on the set of supplied options.
	 * @param options {@link java.util.Collection} of {@link java.lang.String} options.
	 * @return boolean indicating successful retention of options.
	 */
	public boolean retainAllOptions(Collection<String> options) {
		return this.options.retainAll(options);
	}

	/**
	 * {@inheritDoc}
	 * <p>
	 * Unlike {@link BasicAttribute}, adding a value to an unordered attribute that has
	 * many string values does not compare it with each of them.
	 */
	@Override
	public boolean add(Object attrVal) {
		if (isOrdered() || this.valueIndexUnsupported) {
			return super.add(attrVal);
		}
		if (!(attrVal instanceof String value)) {
			discardValueIndex();
			this.valueIndexUnsupported = true;
			return super.add(attrVal);
		}
		Set<String> index = this.valueIndex;
		if (index == null) {
			if (this.values.size() < VALUE_INDEX_THRESHOLD) {
				return super.add(attrVal);
			}
			index = buildValueIndex();
			if (index == null) {
				return super.add(attrVal);
			}
		}
		if (!index.add(value)) {
			return false;
		}
		this.values.addElement(value);
		return true;
	}

	@Override
	public void add(int ix, Object attrVal) {
		discardValueIndex();
		super.add(ix, attrVal);
	}

	@Override
	public boolean remove(Object attrval) {
		discardValueIndex();
		return super.remove(attrval);
	}

	@Override
	public Object remove(int ix) {
		discardValueIndex();
		return super.remove(ix);
	}

	@Override
	public Object set(int ix, Object attrVal) {
		discardValueIndex();
		return super.set(ix, attrVal);
	}

	@Override
	public void clear() {
		discardValueIndex();
		this.valueIndexUnsupported = false;
		super.clear();
	}

	@Override
	public Object clone() {
		LdapAttribute clone = (LdapAttribute) super.clone();
		clone.valueIndex = null;
		return clone;
	}

	private void discardValueIndex() {
		this.valueIndex = null;
	}

	private @Nullable Set<String> buildValueIndex() {
		Set<String> index = new HashSet<>();
		for (Object existing : this.values) {
			if (!(existing instanceof String string)) {
				this.valueIndexUnsupported = true;
				return null;
			}
			index.add(string);
		}
		this.valueIndex = index;
		return index;
	}

}

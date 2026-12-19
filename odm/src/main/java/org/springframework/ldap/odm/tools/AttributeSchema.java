/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.odm.tools;

import javax.lang.model.SourceVersion;

import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

/**
 * Simple value class to hold the schema of an attribute.
 * <p>
 * It is only public to allow Freemarker access.
 *
 * @author Paul Harvey &lt;paul.at.pauls-place.me.uk&gt;
 */
public final class AttributeSchema {

	private final String name;

	private final String javaName;

	private final String syntax;

	private final boolean isMultiValued;

	private final boolean isPrimitive;

	private final String scalarType;

	private final boolean isBinary;

	private final boolean isArray;

	public AttributeSchema(final String name, final String syntax, final boolean isMultiValued,
			final boolean isPrimitive, final boolean isBinary, final boolean isArray, final String scalarType) {
		this.name = name;
		this.javaName = StringUtils.replace(name, "-", "");
		Assert.isTrue(SourceVersion.isIdentifier(this.javaName),
				() -> String.format("Attribute name \"%1$s\" does not produce a valid Java identifier", name));
		this.syntax = syntax;
		this.isMultiValued = isMultiValued;
		this.isPrimitive = isPrimitive;
		this.scalarType = scalarType;
		this.isBinary = isBinary;
		this.isArray = isArray;
	}

	public boolean getIsArray() {
		return this.isArray;
	}

	public boolean getIsBinary() {
		return this.isBinary;
	}

	public boolean getIsPrimitive() {
		return this.isPrimitive;
	}

	public String getScalarType() {
		return this.scalarType;
	}

	public String getName() {
		return this.name;
	}

	public String getJavaName() {
		return this.javaName;
	}

	public String getSyntax() {
		return this.syntax;
	}

	public boolean getIsMultiValued() {
		return this.isMultiValued;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (obj == null) {
			return false;
		}
		if (getClass() != obj.getClass()) {
			return false;
		}
		AttributeSchema other = (AttributeSchema) obj;
		if (this.isArray != other.isArray) {
			return false;
		}
		if (this.isBinary != other.isBinary) {
			return false;
		}
		if (this.isMultiValued != other.isMultiValued) {
			return false;
		}
		if (this.isPrimitive != other.isPrimitive) {
			return false;
		}
		if (this.name == null) {
			if (other.name != null) {
				return false;
			}
		}
		else if (!this.name.equals(other.name)) {
			return false;
		}
		if (this.scalarType == null) {
			if (other.scalarType != null) {
				return false;
			}
		}
		else if (!this.scalarType.equals(other.scalarType)) {
			return false;
		}
		if (this.syntax == null) {
			if (other.syntax != null) {
				return false;
			}
		}
		else if (!this.syntax.equals(other.syntax)) {
			return false;
		}
		return true;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + (this.isArray ? 1231 : 1237);
		result = prime * result + (this.isBinary ? 1231 : 1237);
		result = prime * result + (this.isMultiValued ? 1231 : 1237);
		result = prime * result + (this.isPrimitive ? 1231 : 1237);
		result = prime * result + ((this.name == null) ? 0 : this.name.hashCode());
		result = prime * result + ((this.scalarType == null) ? 0 : this.scalarType.hashCode());
		result = prime * result + ((this.syntax == null) ? 0 : this.syntax.hashCode());
		return result;
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {

		return String.format(
				"{ name=%1$s, syntax=%2$s, isMultiValued=%3$s, isPrimitive=%4$s, isBinary=%5$s, isArray=%6$s, scalarType=%7$s }",
				this.name, this.syntax, this.isMultiValued, this.isPrimitive, this.isBinary, this.isArray,
				this.scalarType);
	}

}

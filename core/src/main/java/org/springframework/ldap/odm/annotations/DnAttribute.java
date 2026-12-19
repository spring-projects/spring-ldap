/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.odm.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Maps a Java field to a component of an entry's distinguished name. Fields annotated
 * with this annotation will be automatically populated with values from the distinguished
 * names of found entries. Annotated fields must be of type <code>String</code>.
 * <p>
 * For automatic calculation of the DN of an entry to work, the {@link #index()} value
 * must be specified on all DnAttribute annotations in that class, and these attribute
 * values, prepended with the
 * {@link org.springframework.ldap.odm.annotations.Entry#base()} value will be used to
 * figure out the distinguished name of entries to create and update.
 * </p>
 *
 * @author Mattias Hellborg Arthursson
 * @since 2.0
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface DnAttribute {

	/**
	 * The name of the distinguished name attribute.
	 * @return the attribute name.
	 */
	String value();

	/**
	 * The index of this attribute in the calculated distinguished name of an entry.
	 * @return the 0-based index of this attribute.
	 */
	int index() default -1;

}

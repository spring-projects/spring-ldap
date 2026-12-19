/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.schema;

import javax.naming.NamingException;

/**
 * The specification interface is implemented to declare rules that a record must conform
 * to. The motivation behind this class was to provide a mechanism to enable schema
 * validations.
 *
 * @param <T>
 * @author Keith Barlow
 */
public interface Specification<T> {

	boolean isSatisfiedBy(T record) throws NamingException;

}

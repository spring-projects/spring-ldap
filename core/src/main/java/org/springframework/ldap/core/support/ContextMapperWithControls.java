/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.core.support;

import javax.naming.NamingException;
import javax.naming.ldap.HasControls;

import org.springframework.ldap.core.ContextMapper;

/**
 * Extension of the {@link org.springframework.ldap.core.ContextMapper} interface that
 * allows controls to be passed to the mapper implementation. Uses Java 5 covariant return
 * types to override the return type of the
 * {@link #mapFromContextWithControls(Object, javax.naming.ldap.HasControls)} method to be
 * the type parameter T.
 *
 * @param <T> return type of the
 * {@link #mapFromContextWithControls(Object, javax.naming.ldap.HasControls)} method
 * @author Tim Terry
 * @author Ulrik Sandberg
 */
public interface ContextMapperWithControls<T> extends ContextMapper<T> {

	T mapFromContextWithControls(Object ctx, HasControls hasControls) throws NamingException;

}

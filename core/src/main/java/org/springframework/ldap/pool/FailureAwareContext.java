/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.pool;

/**
 * A {@link javax.naming.Context} that is aware of whether it has experienced a failure.
 *
 * @author Mattias Hellborg Arthursson
 */
public interface FailureAwareContext {

	boolean hasFailed();

}

/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.pool2.validation;

import javax.naming.directory.DirContext;

import org.springframework.ldap.core.ContextSource;
import org.springframework.ldap.pool2.DirContextType;

/**
 * A validator for {@link DirContext}s.
 *
 * @author Eric Dalquist
 */
public interface DirContextValidator {

	/**
	 * Validates the {@link DirContext}. A valid {@link DirContext} should be able to
	 * answer queries and if applicable write to the directory.
	 * @param contextType The type of the {@link DirContext}, refers to if
	 * {@link ContextSource#getReadOnlyContext()} or
	 * {@link ContextSource#getReadWriteContext()} was called to create the
	 * {@link DirContext}
	 * @param dirContext The {@link DirContext} to validate.
	 * @return <code>true</code> if the {@link DirContext} operated correctly during
	 * validation.
	 */
	boolean validateDirContext(DirContextType contextType, DirContext dirContext);

}

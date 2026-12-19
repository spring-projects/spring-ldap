/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.filter;

import java.beans.PropertyEditorSupport;

/**
 * Property editor for {@link Filter} instances. Creates {@link HardcodedFilter}
 * instances.
 *
 * @author Mathieu Larchet
 */
public class FilterEditor extends PropertyEditorSupport {

	public void setAsText(String text) throws IllegalArgumentException {
		setValue(new HardcodedFilter(text));
	}

}

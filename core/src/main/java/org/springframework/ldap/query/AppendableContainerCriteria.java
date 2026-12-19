/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.query;

import org.springframework.ldap.filter.Filter;

/**
 * A {@link ContainerCriteria} that filters can be appended to.
 *
 * @author Mattias Hellborg Arthursson
 */
interface AppendableContainerCriteria extends ContainerCriteria {

	ContainerCriteria append(Filter filter);

}

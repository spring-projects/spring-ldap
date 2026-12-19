/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.pool2;

import org.apache.commons.pool2.PooledObject;
import org.apache.commons.pool2.impl.EvictionConfig;
import org.apache.commons.pool2.impl.EvictionPolicy;

/**
 * A dummy {@link EvictionPolicy} implementation to test pool2 config.
 *
 * @author Anindya Chatterjee
 */
public class DummyEvictionPolicy implements EvictionPolicy {

	/**
	 * @see EvictionPolicy#evict(EvictionConfig, PooledObject, int)
	 *
	 */
	@Override
	public boolean evict(EvictionConfig config, PooledObject underTest, int idleCount) {
		return false;
	}

}

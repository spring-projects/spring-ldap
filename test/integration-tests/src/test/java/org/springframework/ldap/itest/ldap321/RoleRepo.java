/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.itest.ldap321;

import java.util.HashMap;
import java.util.Map;

import org.springframework.transaction.annotation.Transactional;

/**
 * @author Rob Winch
 */
public class RoleRepo {

	@Transactional
	public Map<String, String> queryRoleMap() {
		return new HashMap<>();
	}

}

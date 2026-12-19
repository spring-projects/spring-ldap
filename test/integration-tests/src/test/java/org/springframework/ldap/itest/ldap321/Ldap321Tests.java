/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.itest.ldap321;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Rob Winch
 */
@ExtendWith(SpringExtension.class)
@ContextConfiguration("classpath:ldap321.xml")
@Transactional
@Rollback
public class Ldap321Tests {

	@Autowired
	private RoleRepo roleRepo;

	@Test
	public void testQueryRoleMap() throws Exception {
		Map<String, String> roleMap = this.roleRepo.queryRoleMap();
		assertThat(roleMap).isNotNull();

		for (String roleName : roleMap.keySet()) {
			System.out.println(roleName + ":" + roleMap.get(roleName));
		}
	}

}

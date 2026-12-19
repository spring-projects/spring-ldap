/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.itest.transaction.compensating.manager;

public class DummyServiceImpl {

	private DummyDao dummyDaoImpl;

	public void setDummyDaoImpl(DummyDao dummyDaoImpl) {
		this.dummyDaoImpl = dummyDaoImpl;
	}

}

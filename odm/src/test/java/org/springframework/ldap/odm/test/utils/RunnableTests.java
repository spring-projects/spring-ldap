/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.odm.test.utils;

// Interface to implement for tests to be run by ExecuteRunnable
public interface RunnableTests<T> {

	void runTest(T testData) throws Exception;

}

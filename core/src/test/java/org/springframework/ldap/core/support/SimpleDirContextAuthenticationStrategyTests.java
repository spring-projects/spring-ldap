/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.core.support;

import java.util.Hashtable;

import javax.naming.Context;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.ldap.AuthenticationException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

public class SimpleDirContextAuthenticationStrategyTests {

	private SimpleDirContextAuthenticationStrategy tested;

	@BeforeEach
	public void setUp() throws Exception {
		this.tested = new SimpleDirContextAuthenticationStrategy();
	}

	@Test
	public void testSetupEnvironment() {
		Hashtable env = new Hashtable();
		this.tested.setupEnvironment(env, "cn=John Doe", "pw");

		assertThat(env.get(Context.SECURITY_AUTHENTICATION)).isEqualTo("simple");
		assertThat(env.get(Context.SECURITY_PRINCIPAL)).isEqualTo("cn=John Doe");
		assertThat(env.get(Context.SECURITY_CREDENTIALS)).isEqualTo("pw");
	}

	@Test
	public void testProcessContextAfterCreation() {
		Hashtable env = new Hashtable();
		this.tested.processContextAfterCreation(null, "cn=John Doe", "pw");

		assertThat(env.isEmpty()).isTrue();
	}

	@Test
	public void setupEnvironmentWhenUserDnIsSetAndPasswordIsEmptyThenAuthenticationException() {
		Hashtable<String, Object> env = new Hashtable<>();
		assertThatExceptionOfType(AuthenticationException.class)
			.isThrownBy(() -> this.tested.setupEnvironment(env, "cn=John Doe", ""));
	}

	@Test
	public void setupEnvironmentWhenUserDnIsSetAndPasswordIsNullThenAuthenticationException() {
		Hashtable<String, Object> env = new Hashtable<>();
		assertThatExceptionOfType(AuthenticationException.class)
			.isThrownBy(() -> this.tested.setupEnvironment(env, "cn=John Doe", null));
	}

	@Test
	public void setupEnvironmentWhenUserDnAndPasswordAreEmptyThenSucceeds() {
		Hashtable<String, Object> env = new Hashtable<>();
		this.tested.setupEnvironment(env, "", "");
		assertThat(env.get(Context.SECURITY_AUTHENTICATION)).isEqualTo("simple");
		assertThat(env.get(Context.SECURITY_PRINCIPAL)).isEqualTo("");
		assertThat(env.get(Context.SECURITY_CREDENTIALS)).isEqualTo("");
	}

}

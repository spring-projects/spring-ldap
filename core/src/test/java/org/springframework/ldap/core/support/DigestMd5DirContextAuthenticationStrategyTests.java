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

@SuppressWarnings("deprecation")
public class DigestMd5DirContextAuthenticationStrategyTests {

	private DigestMd5DirContextAuthenticationStrategy tested;

	@BeforeEach
	public void setUp() {
		this.tested = new DigestMd5DirContextAuthenticationStrategy();
	}

	@Test
	public void setupEnvironmentSetsAuthenticationPrincipalAndCredentials() {
		Hashtable<String, Object> env = new Hashtable<>();
		this.tested.setupEnvironment(env, "username", "pw");

		assertThat(env.get(Context.SECURITY_AUTHENTICATION)).isEqualTo("DIGEST-MD5");
		assertThat(env.get(Context.SECURITY_PRINCIPAL)).isEqualTo("username");
		assertThat(env.get(Context.SECURITY_CREDENTIALS)).isEqualTo("pw");
	}

	@Test
	public void setupEnvironmentWhenUserDnIsSetAndPasswordIsEmptyThenAuthenticationException() {
		Hashtable<String, Object> env = new Hashtable<>();
		assertThatExceptionOfType(AuthenticationException.class)
			.isThrownBy(() -> this.tested.setupEnvironment(env, "username", ""));
	}

	@Test
	public void setupEnvironmentWhenUserDnIsSetAndPasswordIsNullThenAuthenticationException() {
		Hashtable<String, Object> env = new Hashtable<>();
		assertThatExceptionOfType(AuthenticationException.class)
			.isThrownBy(() -> this.tested.setupEnvironment(env, "username", null));
	}

}

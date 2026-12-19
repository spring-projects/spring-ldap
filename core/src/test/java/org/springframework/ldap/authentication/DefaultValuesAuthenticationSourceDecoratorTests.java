/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.authentication;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.ldap.core.AuthenticationSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.fail;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.mock;

public class DefaultValuesAuthenticationSourceDecoratorTests {

	private static final String DEFAULT_PASSWORD = "defaultPassword";

	private static final String DEFAULT_USER = "cn=defaultUser";

	private DefaultValuesAuthenticationSourceDecorator tested;

	private AuthenticationSource authenticationSourceMock;

	@BeforeEach
	public void setUp() throws Exception {
		this.authenticationSourceMock = mock(AuthenticationSource.class);
		this.tested = new DefaultValuesAuthenticationSourceDecorator();
		this.tested.setDefaultUser(DEFAULT_USER);
		this.tested.setDefaultPassword(DEFAULT_PASSWORD);
		this.tested.setTarget(this.authenticationSourceMock);
	}

	@Test
	public void testGetPrincipal_TargetHasPrincipal() {
		given(this.authenticationSourceMock.getPrincipal()).willReturn("cn=someUser");
		String principal = this.tested.getPrincipal();

		assertThat(principal).isEqualTo("cn=someUser");
	}

	@Test
	public void testGetPrincipal_TargetHasNoPrincipal() {
		given(this.authenticationSourceMock.getPrincipal()).willReturn("");

		String principal = this.tested.getPrincipal();

		assertThat(principal).isEqualTo(DEFAULT_USER);
	}

	@Test
	public void testGetCredentials_TargetHasPrincipal() {
		given(this.authenticationSourceMock.getPrincipal()).willReturn("cn=someUser");
		given(this.authenticationSourceMock.getCredentials()).willReturn("somepassword");

		String credentials = this.tested.getCredentials();

		assertThat(credentials).isEqualTo("somepassword");
	}

	@Test
	public void testGetCredentials_TargetHasNoPrincipal() {
		given(this.authenticationSourceMock.getPrincipal()).willReturn("");
		given(this.authenticationSourceMock.getCredentials()).willReturn("somepassword");

		String credentials = this.tested.getCredentials();

		assertThat(credentials).isEqualTo(DEFAULT_PASSWORD);
	}

	@Test
	public void testAfterPropertiesSet_noTarget() throws Exception {
		this.tested.setTarget(null);
		try {
			this.tested.afterPropertiesSet();
			fail("IllegalArgumentException expected");
		}
		catch (IllegalArgumentException expected) {
			assertThat(true).isTrue();
		}
	}

	@Test
	public void testAfterPropertiesSet_noDefaultUser() throws Exception {
		this.tested.setDefaultUser(null);
		try {
			this.tested.afterPropertiesSet();
			fail("IllegalArgumentException expected");
		}
		catch (IllegalArgumentException expected) {
			assertThat(true).isTrue();
		}
	}

	@Test
	public void testAfterPropertiesSet_noDefaultPassword() throws Exception {
		this.tested.setDefaultPassword(null);
		try {
			this.tested.afterPropertiesSet();
			fail("IllegalArgumentException expected");
		}
		catch (IllegalArgumentException expected) {
			assertThat(true).isTrue();
		}
	}

}

/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.core.support;

import java.util.HashMap;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.NoSuchBeanDefinitionException;
import org.springframework.context.ApplicationContext;
import org.springframework.ldap.core.DistinguishedName;
import org.springframework.ldap.support.LdapUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.mock;
import static org.mockito.BDDMockito.verify;

/**
 * Unit tests for {@link BaseLdapPathBeanPostProcessor}.
 *
 * @author Mattias Hellborg Arthursson
 */
public class BaseLdapPathBeanPostProcessorTests {

	private BaseLdapPathBeanPostProcessor tested;

	private BaseLdapPathAware ldapPathAwareMock;

	private ApplicationContext applicationContextMock;

	private BaseLdapNameAware ldapNameAwareMock;

	@BeforeEach
	public void setUp() throws Exception {
		this.tested = new BaseLdapPathBeanPostProcessor();

		this.ldapPathAwareMock = mock(BaseLdapPathAware.class);
		this.ldapNameAwareMock = mock(BaseLdapNameAware.class);

		this.applicationContextMock = mock(ApplicationContext.class);

		this.tested.setApplicationContext(this.applicationContextMock);
	}

	@Test
	public void testPostProcessBeforeInitializationWithLdapPathAwareBasePathSet() throws Exception {
		String expectedPath = "dc=example, dc=com";
		this.tested.setBasePath(new DistinguishedName(expectedPath));

		Object result = this.tested.postProcessBeforeInitialization(this.ldapPathAwareMock, "someName");

		verify(this.ldapPathAwareMock).setBaseLdapPath(new DistinguishedName(expectedPath));

		assertThat(result).isSameAs(this.ldapPathAwareMock);
	}

	@Test
	public void testPostProcessBeforeInitializationWithLdapNameAwareBasePathSet() throws Exception {
		String expectedPath = "dc=example, dc=com";
		this.tested.setBasePath(expectedPath);

		Object result = this.tested.postProcessBeforeInitialization(this.ldapNameAwareMock, "someName");

		verify(this.ldapNameAwareMock).setBaseLdapPath(LdapUtils.newLdapName(expectedPath));

		assertThat(result).isSameAs(this.ldapNameAwareMock);
	}

	@Test
	public void testPostProcessBeforeInitializationWithLdapPathAwareNoBasePathSet() throws Exception {
		final LdapContextSource expectedContextSource = new LdapContextSource();
		String expectedPath = "dc=example, dc=com";
		expectedContextSource.setBase(expectedPath);

		this.tested = new BaseLdapPathBeanPostProcessor() {
			BaseLdapPathSource getBaseLdapPathSourceFromApplicationContext() {
				return expectedContextSource;
			}
		};

		Object result = this.tested.postProcessBeforeInitialization(this.ldapPathAwareMock, "someName");

		verify(this.ldapPathAwareMock).setBaseLdapPath(new DistinguishedName(expectedPath));

		assertThat(result).isSameAs(this.ldapPathAwareMock);
	}

	@Test
	public void testPostProcessBeforeInitializationWithLdapNameAwareNoBasePathSet() throws Exception {
		final LdapContextSource expectedContextSource = new LdapContextSource();
		String expectedPath = "dc=example, dc=com";
		expectedContextSource.setBase(expectedPath);

		this.tested = new BaseLdapPathBeanPostProcessor() {
			BaseLdapPathSource getBaseLdapPathSourceFromApplicationContext() {
				return expectedContextSource;
			}
		};

		Object result = this.tested.postProcessBeforeInitialization(this.ldapNameAwareMock, "someName");

		verify(this.ldapNameAwareMock).setBaseLdapPath(LdapUtils.newLdapName(expectedPath));

		assertThat(result).isSameAs(this.ldapNameAwareMock);
	}

	@Test
	public void testGetAbstractContextSourceFromApplicationContext() throws Exception {
		given(this.applicationContextMock.getBeanNamesForType(BaseLdapPathSource.class))
			.willReturn(new String[] { "contextSource" });
		final LdapContextSource expectedContextSource = new LdapContextSource();

		HashMap<String, BaseLdapPathSource> expectedBeans = new HashMap<>() {
			{
				put("dummy", expectedContextSource);
			}
		};
		given(this.applicationContextMock.getBeansOfType(BaseLdapPathSource.class)).willReturn(expectedBeans);

		BaseLdapPathSource result = this.tested.getBaseLdapPathSourceFromApplicationContext();

		assertThat(result).isSameAs(expectedContextSource);
	}

	@Test
	public void testGetAbstractContextSourceFromApplicationContextNoContextSource() {
		assertThatExceptionOfType(NoSuchBeanDefinitionException.class).isThrownBy(() -> {
			given(this.applicationContextMock.getBeanNamesForType(BaseLdapPathSource.class)).willReturn(new String[0]);

			this.tested.getBaseLdapPathSourceFromApplicationContext();
		});
	}

	@Test
	public void testGetAbstractContextSourceFromApplicationContextTwoContextSources() {
		assertThatExceptionOfType(NoSuchBeanDefinitionException.class).isThrownBy(() -> {
			given(this.applicationContextMock.getBeanNamesForType(BaseLdapPathSource.class)).willReturn(new String[2]);

			this.tested.getBaseLdapPathSourceFromApplicationContext();
		});
	}

	@Test
	public void testGetAbstractContextSourceFromApplicationContextTwoContextSourcesAndSpecifiedName() throws Exception {
		LdapContextSource expectedContextSource = new LdapContextSource();

		this.tested.setBaseLdapPathSourceName("myContextSource");
		given(this.applicationContextMock.getBean("myContextSource")).willReturn(expectedContextSource);

		this.tested.getBaseLdapPathSourceFromApplicationContext();
	}

}

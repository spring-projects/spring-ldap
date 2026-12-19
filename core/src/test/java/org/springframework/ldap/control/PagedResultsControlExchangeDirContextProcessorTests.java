/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.control;

import javax.naming.ldap.Control;
import javax.naming.ldap.LdapContext;
import javax.naming.ldap.PagedResultsControl;
import javax.naming.ldap.PagedResultsResponseControl;
import javax.naming.ldap.SortControl;

import com.sun.jndi.ldap.ctl.DirSyncResponseControl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.mock;
import static org.mockito.Mockito.verify;

/**
 * @author Josh Cummings
 * @author Ngoc Nhan
 */
class PagedResultsControlExchangeDirContextProcessorTests {

	private LdapContext ldapContextMock;

	private PagedResultsControlExchangeDirContextProcessor tested;

	@BeforeEach
	void setUp() {
		this.ldapContextMock = mock();
	}

	@Test
	void preProcessWhenPagedRequestControlsThenReplaces() throws Exception {

		this.defaultCriticalPagedResultsControlExchangeDirContextProcessor();

		Control[] request = new Control[] { new PagedResultsControl(15, false) };
		given(this.ldapContextMock.getRequestControls()).willReturn(request);
		this.tested.preProcess(this.ldapContextMock);
		ArgumentCaptor<Control[]> captor = ArgumentCaptor.forClass(Control[].class);
		verify(this.ldapContextMock).setRequestControls(captor.capture());
		Control[] controls = captor.getValue();
		assertThat(controls).hasSize(1);
		assertThat(controls[0]).isInstanceOf(PagedResultsControl.class);
		assertThat(this.tested.getExchange().getRequest()).isSameAs(controls[0]);
		assertThat(this.tested.getExchange().getRequest().isCritical()).isTrue();
	}

	@Test
	void preProcessWhenNoRequestControlsThenAdds() throws Exception {

		this.defaultCriticalPagedResultsControlExchangeDirContextProcessor();

		this.tested.preProcess(this.ldapContextMock);
		ArgumentCaptor<Control[]> captor = ArgumentCaptor.forClass(Control[].class);
		verify(this.ldapContextMock).setRequestControls(captor.capture());
		Control[] controls = captor.getValue();
		assertThat(controls).hasExactlyElementsOfTypes(PagedResultsControl.class);
	}

	@Test
	void preProcessWhenRequestControlsThenAdds() throws Exception {

		this.defaultCriticalPagedResultsControlExchangeDirContextProcessor();

		Control[] request = new Control[] { new SortControl("key", true) };
		given(this.ldapContextMock.getRequestControls()).willReturn(request);
		this.tested.preProcess(this.ldapContextMock);
		ArgumentCaptor<Control[]> captor = ArgumentCaptor.forClass(Control[].class);
		verify(this.ldapContextMock).setRequestControls(captor.capture());
		Control[] controls = captor.getValue();
		assertThat(controls).hasExactlyElementsOfTypes(SortControl.class, PagedResultsControl.class);
		assertThat(controls[1]).isInstanceOf(PagedResultsControl.class);
		assertThat(this.tested.getExchange().getRequest()).isSameAs(controls[1]);
	}

	@Test
	void postProcessWhenResponsesThenUsesPagedResultsResponseControl() throws Exception {

		this.defaultCriticalPagedResultsControlExchangeDirContextProcessor();

		byte resultSize = 64;
		byte[] cookie = new byte[3];
		byte[] prefix = new byte[] { 30, 5, 2, 1, resultSize, 4, (byte) cookie.length };
		byte[] value = new byte[prefix.length + cookie.length];
		System.arraycopy(prefix, 0, value, 0, prefix.length);
		PagedResultsResponseControl response = new PagedResultsResponseControl(PagedResultsResponseControl.OID, true,
				value);
		given(this.ldapContextMock.getResponseControls())
			.willReturn(new Control[] { response, new DirSyncResponseControl("dummy", true, null) });
		this.tested.postProcess(this.ldapContextMock);
		assertThat(this.tested.getExchange().getResponse()).isNotNull();
		assertThat(this.tested.hasMore()).isTrue();
		assertThat(this.tested.getExchange().getResponse().getResultSize()).isEqualTo(resultSize);
		assertThat(this.tested.getExchange().getResponse().getCookie()).isEqualTo(cookie);
	}

	@Test
	void preProcessWhenNonCriticalPagedRequestControlsThenReplaces() throws Exception {

		this.nonCriticalPagedResultsControlExchangeDirContextProcessor();

		Control[] request = new Control[] { new PagedResultsControl(15, false) };
		given(this.ldapContextMock.getRequestControls()).willReturn(request);
		this.tested.preProcess(this.ldapContextMock);

		ArgumentCaptor<Control[]> captor = ArgumentCaptor.forClass(Control[].class);
		verify(this.ldapContextMock).setRequestControls(captor.capture());
		Control[] controls = captor.getValue();

		assertThat(controls).hasSize(1);
		assertThat(controls[0]).isInstanceOf(PagedResultsControl.class);
		assertThat(this.tested.getExchange().getRequest()).isSameAs(controls[0]);
		assertThat(this.tested.getExchange().getRequest().isCritical()).isFalse();
	}

	@Test
	void postProcessWhenCriticalRequestAndNoResponseThenThrowsException() {

		this.defaultCriticalPagedResultsControlExchangeDirContextProcessor();

		assertThatExceptionOfType(IllegalArgumentException.class)
			.isThrownBy(() -> this.tested.postProcess(this.ldapContextMock))
			.withMessage("Cannot proceed without a response control when the request control is critical");
	}

	@Test
	void postProcessWhenNonCriticalRequestAndNoResponseThenCompletes() throws Exception {

		this.nonCriticalPagedResultsControlExchangeDirContextProcessor();

		this.tested.postProcess(this.ldapContextMock);
		assertThat(this.tested.getExchange().getResponse()).isNull();
		assertThat(this.tested.hasMore()).isFalse();
	}

	@Test
	void withoutResponseWhenNonCriticalThenDropsCookieAndStaysNonCritical() {

		PagedResultsResponseControl response = mock();
		given(response.getCookie()).willReturn(new byte[] { 1, 2, 3 });
		PagedResultsControlExchange withCookie = new PagedResultsControlExchange(20, false).withResponse(response);

		ControlExchange<PagedResultsControl, PagedResultsResponseControl> result = withCookie.withoutResponse();

		assertThat(withCookie.getRequest().getEncodedValue())
			.isNotEqualTo(new PagedResultsControlExchange(20, false).getRequest().getEncodedValue());
		assertThat(result.getResponse()).isNull();
		assertThat(result.getRequest().isCritical()).isFalse();
		assertThat(result.getRequest().getEncodedValue())
			.isEqualTo(new PagedResultsControlExchange(20, false).getRequest().getEncodedValue());
	}

	private void defaultCriticalPagedResultsControlExchangeDirContextProcessor() {

		this.tested = new PagedResultsControlExchangeDirContextProcessor(20);
	}

	private void nonCriticalPagedResultsControlExchangeDirContextProcessor() {

		this.tested = new PagedResultsControlExchangeDirContextProcessor(20, false);
	}

}

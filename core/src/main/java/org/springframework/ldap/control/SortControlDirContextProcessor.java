/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.control;

import javax.naming.ldap.Control;

import org.jspecify.annotations.NullUnmarked;

/**
 * DirContextProcessor implementation for managing the SortControl. Note that this class
 * is stateful, so a new instance needs to be instantiated for each new search.
 *
 * @author Ulrik Sandberg
 * @deprecated please use {@link ControlExchangeDirContextProcessor} and
 * {@link SortControlExchange} instead
 */
@Deprecated
@NullUnmarked
public class SortControlDirContextProcessor extends AbstractFallbackRequestAndResponseControlDirContextProcessor {

	private static final String DEFAULT_REQUEST_CONTROL = "javax.naming.ldap.SortControl";

	private static final String FALLBACK_REQUEST_CONTROL = "com.sun.jndi.ldap.ctl.SortControl";

	private static final String DEFAULT_RESPONSE_CONTROL = "javax.naming.ldap.SortResponseControl";

	private static final String FALLBACK_RESPONSE_CONTROL = "com.sun.jndi.ldap.ctl.SortResponseControl";

	/**
	 * What key to sort on.
	 */
	String sortKey;

	/**
	 * Whether the search result actually was sorted.
	 */
	private boolean sorted;

	/**
	 * The result code of the supposedly sorted search.
	 */
	private int resultCode;

	/**
	 * Constructs a new instance using the supplied sort key.
	 * @param sortKey the sort key, i.e. the attribute name to sort on.
	 */
	public SortControlDirContextProcessor(String sortKey) {
		this.sortKey = sortKey;
		this.sorted = false;
		this.resultCode = -1;

		this.defaultRequestControl = DEFAULT_REQUEST_CONTROL;
		this.defaultResponseControl = DEFAULT_RESPONSE_CONTROL;

		this.fallbackRequestControl = FALLBACK_REQUEST_CONTROL;
		this.fallbackResponseControl = FALLBACK_RESPONSE_CONTROL;

		loadControlClasses();
	}

	/**
	 * Check whether the returned values were actually sorted by the server.
	 * @return <code>true</code> if the result was sorted, <code>false</code> otherwise.
	 */
	public boolean isSorted() {
		return this.sorted;
	}

	/**
	 * Get the result code returned by the control.
	 * @return result code.
	 */
	public int getResultCode() {
		return this.resultCode;
	}

	/**
	 * Get the sort key.
	 * @return the sort key.
	 */
	public String getSortKey() {
		return this.sortKey;
	}

	/*
	 * @see org.springframework.ldap.control.AbstractRequestControlDirContextProcessor
	 * #createRequestControl()
	 */
	public Control createRequestControl() {
		return super.createRequestControl(new Class<?>[] { String[].class, boolean.class },
				new Object[] { new String[] { this.sortKey }, this.critical });
	}

	/*
	 * @see org.springframework.ldap.control.
	 * AbstractFallbackRequestAndResponseControlDirContextProcessor
	 * #handleResponse(java.lang.Object)
	 */
	protected void handleResponse(Object control) {
		this.sorted = (Boolean) invokeMethod("isSorted", this.responseControlClass, control);
		this.resultCode = (Integer) invokeMethod("getResultCode", this.responseControlClass, control);
	}

}

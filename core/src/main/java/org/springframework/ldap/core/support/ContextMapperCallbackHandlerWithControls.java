/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.core.support;

import javax.naming.Binding;
import javax.naming.NameClassPair;
import javax.naming.NamingException;
import javax.naming.ldap.HasControls;

import org.springframework.ldap.core.ContextMapperCallbackHandler;
import org.springframework.ldap.core.ObjectRetrievalException;

/**
 * Currently only per request controls can be inspected via the post process method on a
 * context processor. If a request control gives a different value for each search result,
 * then this cannot be inspected using the existing support classes. An example control
 * that requires this feature would be 1.3.6.1.4.1.42.2.27.9.5.8 Account usability
 * control, that can be used with for example the Sun ONE or the OpenDS directory servers.
 *
 * The extended callback handler can pass hasControls to mapper.
 *
 * @author Tim Terry
 * @author Ulrik Sandberg
 */
public class ContextMapperCallbackHandlerWithControls<T> extends ContextMapperCallbackHandler<T> {

	private final ContextMapperWithControls<T> mapper;

	public ContextMapperCallbackHandlerWithControls(final ContextMapperWithControls<T> mapper) {
		super(mapper);
		this.mapper = mapper;
	}

	/*
	 * @see org.springframework.ldap.core.ContextMapperCallbackHandler#
	 * getObjectFromNameClassPair(javax.naming.NameClassPair)
	 */
	public T getObjectFromNameClassPair(final NameClassPair nameClassPair) throws NamingException {
		if (!(nameClassPair instanceof Binding)) {
			throw new IllegalArgumentException("Parameter must be an instance of Binding");
		}

		Binding binding = (Binding) nameClassPair;
		Object object = binding.getObject();
		if (object == null) {
			throw new ObjectRetrievalException("Binding did not contain any object.");
		}
		T result;
		if (nameClassPair instanceof HasControls) {
			result = this.mapper.mapFromContextWithControls(object, (HasControls) nameClassPair);
		}
		else {
			result = this.mapper.mapFromContext(object);
		}
		return result;
	}

}

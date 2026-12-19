/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.odm.core.impl;

import org.springframework.ldap.odm.core.OdmException;

/**
 * Thrown to indicate an error in the annotated meta-data.
 *
 * @author Paul Harvey &lt;paul.at.pauls-place.me.uk&gt;
 *
 */
@SuppressWarnings("serial")
public class MetaDataException extends OdmException {

	public MetaDataException(String message) {
		super(message);
	}

	public MetaDataException(String message, Throwable reason) {
		super(message, reason);
	}

}

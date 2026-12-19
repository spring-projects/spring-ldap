/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.test;

import org.jspecify.annotations.Nullable;

import org.springframework.beans.factory.config.AbstractFactoryBean;
import org.springframework.util.Assert;

/**
 * A {@link org.springframework.beans.factory.FactoryBean} that creates an embedded
 * ApacheDS LDAP server for use in tests.
 *
 * @author Mattias Hellborg Arthursson
 */
public class EmbeddedLdapServerFactoryBean extends AbstractFactoryBean<EmbeddedLdapServer> {

	private int port;

	private @Nullable String partitionName;

	private @Nullable String partitionSuffix;

	@Override
	public Class<?> getObjectType() {
		return EmbeddedLdapServer.class;
	}

	public void setPartitionName(String partitionName) {
		this.partitionName = partitionName;
	}

	public void setPartitionSuffix(String partitionSuffix) {
		this.partitionSuffix = partitionSuffix;
	}

	public void setPort(int port) {
		this.port = port;
	}

	@Override
	protected EmbeddedLdapServer createInstance() throws Exception {
		Assert.notNull(this.partitionSuffix, "partitionSuffix cannot be null");
		Assert.notNull(this.partitionName, "partitionName cannot be null");
		return EmbeddedLdapServer.newEmbeddedServer(this.partitionName, this.partitionSuffix, this.port);
	}

	@Override
	protected void destroyInstance(@Nullable EmbeddedLdapServer instance) throws Exception {
		if (instance != null) {
			instance.shutdown();
		}
	}

}

/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.test.unboundid;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.List;

import org.apache.commons.io.IOUtils;
import org.apache.commons.lang.StringUtils;
import org.jspecify.annotations.Nullable;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.ldap.core.ContextSource;
import org.springframework.ldap.support.LdapUtils;
import org.springframework.util.Assert;

/**
 * Populates an LDAP directory from an LDIF resource on startup.
 *
 * @author Mattias Hellborg Arthursson
 * @since 2.0
 */
public class LdifPopulator implements InitializingBean {

	private @Nullable Resource resource;

	private @Nullable ContextSource contextSource;

	private String base = "";

	private boolean clean = false;

	private String defaultBase = "";

	public void setContextSource(ContextSource contextSource) {
		this.contextSource = contextSource;
	}

	public void setResource(Resource resource) {
		this.resource = resource;
	}

	public void setBase(String base) {
		this.base = base;
	}

	public void setClean(boolean clean) {
		this.clean = clean;
	}

	public void setDefaultBase(String defaultBase) {
		this.defaultBase = defaultBase;
	}

	@Override
	public void afterPropertiesSet() throws Exception {
		Assert.notNull(this.contextSource, "ContextSource must be specified");
		Assert.notNull(this.resource, "Resource must be specified");

		if (!LdapUtils.newLdapName(this.base).equals(LdapUtils.newLdapName(this.defaultBase))) {
			List<String> lines = IOUtils.readLines(this.resource.getInputStream());

			StringWriter sw = new StringWriter();
			PrintWriter writer = new PrintWriter(sw);
			for (String line : lines) {
				writer.println(StringUtils.replace(line, this.defaultBase, this.base));
			}

			writer.flush();
			this.resource = new ByteArrayResource(sw.toString().getBytes("UTF8"));
		}

		if (this.clean) {
			LdapTestUtils.clearSubContexts(this.contextSource, LdapUtils.emptyLdapName());
		}

		LdapTestUtils.loadLdif(this.contextSource, this.resource);
	}

}

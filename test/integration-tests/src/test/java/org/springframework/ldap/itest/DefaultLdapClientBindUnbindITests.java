/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.itest;

import javax.naming.directory.Attributes;
import javax.naming.directory.BasicAttribute;
import javax.naming.directory.BasicAttributes;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ldap.NameNotFoundException;
import org.springframework.ldap.core.DirContextAdapter;
import org.springframework.ldap.core.DirContextOperations;
import org.springframework.ldap.core.LdapClient;
import org.springframework.ldap.support.LdapUtils;
import org.springframework.test.context.ContextConfiguration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/**
 * Tests the bind and unbind methods of LdapTemplate. The test methods in this class tests
 * a little too much, but we need to clean up after binding, so the most efficient way to
 * test is to do it all in one test method. Also, the methods in this class relies on that
 * the lookup method works as it should - that should be ok, since that is verified in a
 * separate test class.
 *
 * @author Mattias Hellborg Arthursson
 */
@ContextConfiguration(locations = { "/conf/ldapClientTestContext.xml" })
public class DefaultLdapClientBindUnbindITests extends AbstractLdapTemplateIntegrationTests {

	@Autowired
	private LdapClient tested;

	private static final String DN = "cn=Some Person4,ou=company1,ou=Sweden";

	@Test
	public void testBindAndUnbindWithAttributes() {
		Attributes attributes = setupAttributes();
		this.tested.bind(DN).attributes(attributes).execute();
		verifyBoundCorrectData();
		this.tested.unbind(DN).execute();
		verifyCleanup();
	}

	@Test
	public void testBindGroupOfUniqueNamesWithNameValues() {
		DirContextAdapter ctx = new DirContextAdapter(LdapUtils.newLdapName("cn=TEST,ou=groups"));
		ctx.addAttributeValue("cn", "TEST");
		ctx.addAttributeValue("objectclass", "top");
		ctx.addAttributeValue("objectclass", "groupOfUniqueNames");
		ctx.addAttributeValue("uniqueMember", LdapUtils.newLdapName("cn=Some Person,ou=company1,ou=Sweden," + base));
		this.tested.bind(ctx.getDn()).object(ctx).execute();
	}

	@Test
	public void testBindAndUnbindWithAttributesUsingLdapName() {
		Attributes attributes = setupAttributes();
		this.tested.bind(LdapUtils.newLdapName(DN)).attributes(attributes).execute();
		verifyBoundCorrectData();
		this.tested.unbind(LdapUtils.newLdapName(DN)).execute();
		verifyCleanup();
	}

	@Test
	public void testBindAndUnbindWithDirContextAdapter() {
		DirContextAdapter adapter = new DirContextAdapter();
		adapter.setAttributeValues("objectclass", new String[] { "top", "person" });
		adapter.setAttributeValue("cn", "Some Person4");
		adapter.setAttributeValue("sn", "Person4");

		this.tested.bind(DN).object(adapter).execute();
		verifyBoundCorrectData();
		this.tested.unbind(DN).execute();
		verifyCleanup();
	}

	@Test
	public void testBindAndUnbindWithDirContextAdapterUsingLdapName() {
		DirContextAdapter adapter = new DirContextAdapter();
		adapter.setAttributeValues("objectclass", new String[] { "top", "person" });
		adapter.setAttributeValue("cn", "Some Person4");
		adapter.setAttributeValue("sn", "Person4");

		this.tested.bind(LdapUtils.newLdapName(DN)).object(adapter).execute();
		verifyBoundCorrectData();
		this.tested.unbind(LdapUtils.newLdapName(DN)).execute();
		verifyCleanup();
	}

	@Test
	public void testBindAndUnbindWithDirContextAdapterOnly() {
		DirContextAdapter adapter = new DirContextAdapter(LdapUtils.newLdapName(DN));
		adapter.setAttributeValues("objectclass", new String[] { "top", "person" });
		adapter.setAttributeValue("cn", "Some Person4");
		adapter.setAttributeValue("sn", "Person4");

		this.tested.bind(DN).object(adapter).execute();
		verifyBoundCorrectData();
		this.tested.unbind(DN).execute();
		verifyCleanup();
	}

	@Test
	public void testBindAndRebindWithDirContextAdapterOnly() {
		DirContextAdapter adapter = new DirContextAdapter(LdapUtils.newLdapName(DN));
		adapter.setAttributeValues("objectclass", new String[] { "top", "person" });
		adapter.setAttributeValue("cn", "Some Person4");
		adapter.setAttributeValue("sn", "Person4");

		this.tested.bind(DN).object(adapter).execute();
		verifyBoundCorrectData();
		adapter.setAttributeValue("sn", "Person4.Changed");
		this.tested.bind(DN).object(adapter).replaceExisting(true).execute();
		verifyReboundCorrectData();
		this.tested.unbind(DN).execute();
		verifyCleanup();
	}

	private Attributes setupAttributes() {
		Attributes attributes = new BasicAttributes();
		BasicAttribute ocattr = new BasicAttribute("objectclass");
		ocattr.add("top");
		ocattr.add("person");
		attributes.put(ocattr);
		attributes.put("cn", "Some Person4");
		attributes.put("sn", "Person4");
		return attributes;
	}

	private void verifyBoundCorrectData() {
		DirContextOperations result = this.tested.search().name(DN).toEntry();
		assertThat(result.getStringAttribute("cn")).isEqualTo("Some Person4");
		assertThat(result.getStringAttribute("sn")).isEqualTo("Person4");
	}

	private void verifyReboundCorrectData() {
		DirContextOperations result = this.tested.search().name(DN).toEntry();
		assertThat(result.getStringAttribute("cn")).isEqualTo("Some Person4");
		assertThat(result.getStringAttribute("sn")).isEqualTo("Person4.Changed");
	}

	private void verifyCleanup() {
		assertThatExceptionOfType(NameNotFoundException.class).describedAs("NameNotFoundException expected")
			.isThrownBy(() -> this.tested.search().name(DN).toEntry());
	}

}

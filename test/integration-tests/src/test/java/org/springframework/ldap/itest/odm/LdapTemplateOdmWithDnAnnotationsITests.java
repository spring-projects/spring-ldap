/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.itest.odm;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.itest.AbstractLdapTemplateIntegrationTests;
import org.springframework.ldap.query.LdapQueryBuilder;
import org.springframework.ldap.support.LdapUtils;
import org.springframework.test.context.ContextConfiguration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.fail;

/**
 * @author Mattias Hellborg Arthursson
 */
@ContextConfiguration(locations = { "/conf/ldapTemplateTestContext.xml" })
public class LdapTemplateOdmWithDnAnnotationsITests extends AbstractLdapTemplateIntegrationTests {

	@Autowired
	private LdapTemplate tested;

	@Test
	public void testFindOne() {
		PersonWithDnAnnotations person = this.tested.findOne(LdapQueryBuilder.query().where("cn").is("Some Person3"),
				PersonWithDnAnnotations.class);

		assertThat(person).isNotNull();
		assertThat(person.getCommonName()).isEqualTo("Some Person3");
		assertThat(person.getSurname()).isEqualTo("Person3");
		assertThat(person.getDesc().get(0)).isEqualTo("Sweden, Company1, Some Person3");
		assertThat(person.getTelephoneNumber()).isEqualTo("+46 555-123654");

		// Automatically calculated
		assertThat(person.getCompany()).isEqualTo("company1");
		assertThat(person.getCountry()).isEqualTo("Sweden");
		assertThat(person.getEntryUuid()).describedAs("The operational attribute 'entryUUID' was not set").isNotEmpty();
	}

	@Test
	public void testFindByDn() {
		PersonWithDnAnnotations person = this.tested
			.findByDn(LdapUtils.newLdapName("cn=Some Person3,ou=company1,ou=Sweden"), PersonWithDnAnnotations.class);

		assertThat(person).isNotNull();
		assertThat(person.getCommonName()).isEqualTo("Some Person3");
		assertThat(person.getSurname()).isEqualTo("Person3");
		assertThat(person.getDesc().get(0)).isEqualTo("Sweden, Company1, Some Person3");
		assertThat(person.getTelephoneNumber()).isEqualTo("+46 555-123654");

		// Automatically calculated
		assertThat(person.getCompany()).isEqualTo("company1");
		assertThat(person.getCountry()).isEqualTo("Sweden");
		assertThat(person.getEntryUuid()).describedAs("The operational attribute 'entryUUID' was not set").isNotEmpty();
	}

	@Test
	public void testFindInCountry() {
		List<PersonWithDnAnnotations> persons = this.tested
			.find(LdapQueryBuilder.query().base("ou=Sweden").where("cn").isPresent(), PersonWithDnAnnotations.class);

		assertThat(persons).hasSize(4);

		PersonWithDnAnnotations person = findPerson(persons, "Some Person3");

		// Automatically calculated
		assertThat(person.getCompany()).isEqualTo("company1");
		assertThat(person.getCountry()).isEqualTo("Sweden");
		assertThat(person.getEntryUuid()).describedAs("The operational attribute 'entryUUID' was not set").isNotEmpty();
	}

	@Test
	public void testFindForStreamInCountry() {
		List<PersonWithDnAnnotations> persons = this.tested
			.findForStream(LdapQueryBuilder.query().base("ou=Sweden").where("cn").isPresent(),
					PersonWithDnAnnotations.class)
			.collect(Collectors.toList());

		assertThat(persons).hasSize(4);

		PersonWithDnAnnotations person = findPerson(persons, "Some Person3");

		// Automatically calculated
		assertThat(person.getCompany()).isEqualTo("company1");
		assertThat(person.getCountry()).isEqualTo("Sweden");
		assertThat(person.getEntryUuid()).describedAs("The operational attribute 'entryUUID' was not set").isNotEmpty();
	}

	private PersonWithDnAnnotations findPerson(List<PersonWithDnAnnotations> persons, String cn) {
		for (PersonWithDnAnnotations person : persons) {
			if (person.getCommonName().equals(cn)) {
				return person;
			}
		}

		fail(String.format("Person with cn %s not found", cn));
		// we'll never get here
		return null;
	}

	@Test
	public void testCreateWithCalculatedDn() {
		PersonWithDnAnnotations person = new PersonWithDnAnnotations();

		// Don't explicitly set DN.
		person.setCommonName("New Person");
		person.setSurname("Person");
		person.setDesc(Arrays.asList("This is the description"));
		person.setTelephoneNumber("0123456");
		person.setCompany("company1");
		person.setCountry("Sweden");

		this.tested.create(person);

		assertThat(this.tested.findAll(PersonWithDnAnnotations.class)).hasSize(6);

		person = this.tested.findByDn(LdapUtils.newLdapName("cn=New Person,ou=company1,ou=Sweden"),
				PersonWithDnAnnotations.class);

		assertThat(person.getCommonName()).isEqualTo("New Person");
		assertThat(person.getSurname()).isEqualTo("Person");
		assertThat(person.getDesc().get(0)).isEqualTo("This is the description");
		assertThat(person.getTelephoneNumber()).isEqualTo("0123456");

		// Automatically calculated
		assertThat(person.getCompany()).isEqualTo("company1");
		assertThat(person.getCountry()).isEqualTo("Sweden");
		assertThat(person.getEntryUuid()).describedAs("The operational attribute 'entryUUID' was not set").isNotEmpty();
	}

	@Test
	public void testUpdate() {
		PersonWithDnAnnotations person = this.tested.findOne(LdapQueryBuilder.query().where("cn").is("Some Person3"),
				PersonWithDnAnnotations.class);

		person.setDesc(Arrays.asList("New Description"));
		String entryUuid = person.getEntryUuid();
		assertThat(entryUuid).describedAs("The operational attribute 'entryUUID' was not set").isNotEmpty();
		String creatorsName = person.getCreatorsName();
		assertThat(creatorsName).describedAs("The operational attribute 'creatorsName' was not set").isNotEmpty();
		this.tested.update(person);

		person = this.tested.findByDn(LdapUtils.newLdapName("cn=Some Person3, ou=company1, ou=Sweden"),
				PersonWithDnAnnotations.class);

		assertThat(person.getCommonName()).isEqualTo("Some Person3");
		assertThat(person.getSurname()).isEqualTo("Person3");
		assertThat(person.getDesc().get(0)).isEqualTo("New Description");
		assertThat(person.getTelephoneNumber()).isEqualTo("+46 555-123654");
		assertThat(person.getEntryUuid()).isEqualTo(entryUuid);
	}

	@Test
	public void testUpdateWithChangedDn() {
		PersonWithDnAnnotations person = this.tested.findOne(LdapQueryBuilder.query().where("cn").is("Some Person3"),
				PersonWithDnAnnotations.class);

		// This should make the entry move
		person.setCountry("Norway");
		String entryUuid = person.getEntryUuid();
		assertThat(entryUuid).describedAs("The operational attribute 'entryUUID' was not set").isNotEmpty();
		this.tested.update(person);

		person = this.tested.findByDn(LdapUtils.newLdapName("cn=Some Person3, ou=company1, ou=Norway"),
				PersonWithDnAnnotations.class);

		assertThat(person.getCommonName()).isEqualTo("Some Person3");
		assertThat(person.getSurname()).isEqualTo("Person3");
		assertThat(person.getCountry()).isEqualTo("Norway");
		assertThat(person.getDesc().get(0)).isEqualTo("Sweden, Company1, Some Person3");
		assertThat(person.getTelephoneNumber()).isEqualTo("+46 555-123654");
		assertThat(person.getEntryUuid()).describedAs("The operational attribute 'entryUUID' was not set").isNotEmpty();
		assertThat(person.getEntryUuid()).isNotEqualTo(entryUuid);
	}

}

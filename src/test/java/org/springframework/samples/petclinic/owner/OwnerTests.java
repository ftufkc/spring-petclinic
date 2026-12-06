/*
 * Copyright 2012-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.springframework.samples.petclinic.owner;

import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OwnerTests {

	@Test
	void addPetAddsPersistedPet() {
		Owner owner = new Owner();
		Pet pet = new Pet();
		pet.setId(5);
		pet.setName("Buddy");

		owner.addPet(pet);

		assertTrue(owner.getPets().contains(pet));
		assertEquals(1, owner.getPets().size());
	}

	@Test
	void addPetDoesNotAddDuplicatePet() {
		Owner owner = new Owner();
		Pet pet = new Pet();
		pet.setId(5);
		pet.setName("Buddy");

		owner.addPet(pet);
		owner.addPet(pet);

		assertEquals(1, owner.getPets().size());
	}

	@Test
	void shouldNotFlagEmailWhenNull() {
		Owner owner = validOwner();

		assertThat(createValidator().validate(owner)).isEmpty();
	}

	@Test
	void shouldNotFlagEmailWhenEmpty() {
		Owner owner = validOwner();
		owner.setEmail("");

		assertThat(createValidator().validate(owner)).isEmpty();
	}

	@Test
	void shouldNotFlagEmailWhenValid() {
		Owner owner = validOwner();
		owner.setEmail("george@example.com");

		assertThat(createValidator().validate(owner)).isEmpty();
	}

	@Test
	void shouldFlagEmailWhenInvalidFormat() {
		Owner owner = validOwner();
		owner.setEmail("invalid-email");

		Set<ConstraintViolation<Owner>> violations = createValidator().validate(owner);

		assertThat(violations).hasSize(1);
		assertThat(violations.iterator().next().getPropertyPath()).hasToString("email");
	}

	@Test
	void shouldFlagEmailWhenDomainHasNoDot() {
		Owner owner = validOwner();
		owner.setEmail("george@localhost");

		Set<ConstraintViolation<Owner>> violations = createValidator().validate(owner);

		assertThat(violations).hasSize(1);
		assertThat(violations.iterator().next().getPropertyPath()).hasToString("email");

		owner.setEmail("user@example");

		violations = createValidator().validate(owner);

		assertThat(violations).hasSize(1);
		assertThat(violations.iterator().next().getPropertyPath()).hasToString("email");
	}

	@Test
	void shouldFlagEmailWhenBlank() {
		Owner owner = validOwner();
		owner.setEmail("   ");

		Set<ConstraintViolation<Owner>> violations = createValidator().validate(owner);

		assertThat(violations).hasSize(1);
		assertThat(violations.iterator().next().getPropertyPath()).hasToString("email");
	}

	@Test
	void shouldFlagEmailWhenLongerThanMaxLength() {
		Owner owner = validOwner();
		owner.setEmail("a".repeat(64) + "@" + "a".repeat(52) + ".com");

		Set<ConstraintViolation<Owner>> violations = createValidator().validate(owner);

		assertThat(violations).hasSize(1);
		assertThat(violations.iterator().next().getPropertyPath()).hasToString("email");
	}

	private Owner validOwner() {
		Owner owner = new Owner();
		owner.setFirstName("George");
		owner.setLastName("Franklin");
		owner.setAddress("110 W. Liberty St.");
		owner.setCity("Madison");
		owner.setTelephone("6085551023");
		return owner;
	}

	private Validator createValidator() {
		LocalValidatorFactoryBean localValidatorFactoryBean = new LocalValidatorFactoryBean();
		localValidatorFactoryBean.afterPropertiesSet();
		return localValidatorFactoryBean;
	}

}

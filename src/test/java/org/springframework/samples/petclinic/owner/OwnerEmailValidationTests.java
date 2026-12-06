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

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Bean Validation tests for the optional {@code email} property of {@link Owner}.
 */
class OwnerEmailValidationTests {

	private Validator createValidator() {
		LocalValidatorFactoryBean localValidatorFactoryBean = new LocalValidatorFactoryBean();
		localValidatorFactoryBean.afterPropertiesSet();
		return localValidatorFactoryBean;
	}

	private Owner ownerWithEmail(String email) {
		Owner owner = new Owner();
		owner.setFirstName("George");
		owner.setLastName("Franklin");
		owner.setAddress("110 W. Liberty St.");
		owner.setCity("Madison");
		owner.setTelephone("6085551023");
		owner.setEmail(email);
		return owner;
	}

	private Set<ConstraintViolation<Owner>> validateEmail(String email) {
		return createValidator().validate(ownerWithEmail(email));
	}

	private void assertNoViolations(String email) {
		assertThat(validateEmail(email)).isEmpty();
	}

	private void assertEmailFormatViolation(String email) {
		Set<ConstraintViolation<Owner>> violations = validateEmail(email);
		assertThat(violations).hasSize(1);
		ConstraintViolation<Owner> violation = violations.iterator().next();
		assertThat(violation.getPropertyPath()).hasToString("email");
		assertThat(violation.getConstraintDescriptor().getAnnotation().annotationType()).isEqualTo(Email.class);
		assertThat(violation.getMessageTemplate()).isEqualTo("{email.invalid}");
	}

	@Test
	void emailIsOptional() {
		assertNoViolations(null);
		assertNoViolations("");
	}

	@Test
	void whitespaceOnlyEmailIsRejected() {
		assertEmailFormatViolation("   ");
	}

	@Test
	void validEmailsAreAccepted() {
		List.of("george.franklin@example.com", "user+tag@example.co.uk", "George.F@Example.COM")
			.forEach(this::assertNoViolations);
	}

	@Test
	void invalidEmailsAreRejected() {
		List.of("abc", "a@b", "a@b.c", "a@b@c.com", "a b@example.com").forEach(this::assertEmailFormatViolation);
	}

	@Test
	void emailOfExactlyMaximumLengthIsAccepted() {
		assertNoViolations("a".repeat(64) + "@" + "b".repeat(51) + ".com");
	}

	@Test
	void emailLongerThanMaximumLengthIsRejected() {
		Set<ConstraintViolation<Owner>> violations = validateEmail("a".repeat(64) + "@" + "b".repeat(52) + ".com");
		assertThat(violations).hasSize(1);
		ConstraintViolation<Owner> violation = violations.iterator().next();
		assertThat(violation.getPropertyPath()).hasToString("email");
		assertThat(violation.getConstraintDescriptor().getAnnotation().annotationType()).isEqualTo(Size.class);
	}

}

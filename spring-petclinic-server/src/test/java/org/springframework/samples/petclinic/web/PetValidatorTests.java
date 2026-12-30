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
package org.springframework.samples.petclinic.web;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.HashMap;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.samples.petclinic.model.Pet;
import org.springframework.samples.petclinic.model.PetType;
import org.springframework.validation.Errors;
import org.springframework.validation.MapBindingResult;

class PetValidatorTests {

    private PetValidator petValidator;

    private Pet pet;

    private PetType petType;

    private Errors errors;

    @BeforeEach
    void setUp() {
        petValidator = new PetValidator();
        pet = new Pet();
        petType = new PetType();
        petType.setName("Dog");
        errors = new MapBindingResult(new HashMap<>(), "pet");
    }

    @Test
    void testValidateValidPet() {
        pet.setName("Buddy");
        pet.setType(petType);
        pet.setBirthDate(LocalDate.of(2020, 1, 1));

        petValidator.validate(pet, errors);

        assertFalse(errors.hasErrors());
    }

    @Test
    void testValidateEmptyPetName() {
        pet.setName("");
        pet.setType(petType);
        pet.setBirthDate(LocalDate.of(2020, 1, 1));

        petValidator.validate(pet, errors);

        assertTrue(errors.hasFieldErrors("name"));
    }

    @Test
    void testValidatePetNameTooLong() {
        pet.setName("A".repeat(31));
        pet.setType(petType);
        pet.setBirthDate(LocalDate.of(2020, 1, 1));

        petValidator.validate(pet, errors);

        assertTrue(errors.hasFieldErrors("name"));
    }

    @Test
    void testValidateMissingTypeForNewPet() {
        pet.setName("Buddy");
        pet.setBirthDate(LocalDate.of(2020, 1, 1));

        petValidator.validate(pet, errors);

        assertTrue(errors.hasFieldErrors("type"));
    }

    @Test
    void testValidateMissingBirthDate() {
        pet.setName("Buddy");
        pet.setType(petType);

        petValidator.validate(pet, errors);

        assertTrue(errors.hasFieldErrors("birthDate"));
    }

}

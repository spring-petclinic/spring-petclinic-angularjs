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

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.samples.petclinic.model.Owner;
import org.springframework.samples.petclinic.model.Pet;
import org.springframework.samples.petclinic.model.PetType;
import org.springframework.samples.petclinic.service.ClinicService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(PetResource.class)
class PetResourceTests {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private ClinicService clinicService;

    @Test
    void shouldGetAPetInJsonFormat() throws Exception {
        Pet pet = setupPet();

        given(clinicService.findPetById(2)).willReturn(pet);

        mvc.perform(get("/owners/2/pets/2").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.id").value(2))
            .andExpect(jsonPath("$.name").value("Basil"))
            .andExpect(jsonPath("$.birthDate").value("2002-08-06"))
            .andExpect(jsonPath("$.type.id").value(6));
    }

    @Test
    void shouldReturnNotFoundWhenPetDoesNotExist() throws Exception {
        given(clinicService.findPetById(99)).willReturn(null);

        mvc.perform(get("/owners/2/pets/99").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNotFound());
    }

    @Test
    void shouldCreatePet() throws Exception {
        Owner owner = new Owner();
        owner.setId(1);
        PetType cat = new PetType();
        cat.setId(1);
        cat.setName("cat");

        given(clinicService.findOwnerById(1)).willReturn(owner);
        given(clinicService.findPetTypes()).willReturn(List.of(cat));

        mvc.perform(post("/owners/1/pets")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\":\"Milo\",\"birthDate\":\"2022-05-10\",\"typeId\":1}"))
            .andExpect(status().isNoContent());
    }

    @Test
    void shouldRejectUnknownPetType() throws Exception {
        Owner owner = new Owner();
        owner.setId(1);
        PetType cat = new PetType();
        cat.setId(1);
        cat.setName("cat");

        given(clinicService.findOwnerById(1)).willReturn(owner);
        given(clinicService.findPetTypes()).willReturn(List.of(cat));

        mvc.perform(post("/owners/1/pets")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\":\"Milo\",\"birthDate\":\"2022-05-10\",\"typeId\":999}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void shouldUpdatePet() throws Exception {
        Pet pet = setupPet();
        PetType hamster = pet.getType();

        given(clinicService.findPetById(2)).willReturn(pet);
        given(clinicService.findPetTypes()).willReturn(List.of(hamster));

        mvc.perform(put("/owners/2/pets/2")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"id\":2,\"name\":\"Basil Jr\",\"birthDate\":\"2002-08-06\",\"typeId\":6}"))
            .andExpect(status().isNoContent());
    }

    private Pet setupPet() {
        Owner owner = new Owner();
        owner.setFirstName("George");
        owner.setLastName("Franklin");

        Pet pet = new Pet();
        pet.setName("Basil");
        pet.setId(2);
        pet.setBirthDate(LocalDate.of(2002, 8, 6));

        PetType petType = new PetType();
        petType.setId(6);
        petType.setName("hamster");
        pet.setType(petType);

        owner.addPet(pet);
        return pet;
    }

}

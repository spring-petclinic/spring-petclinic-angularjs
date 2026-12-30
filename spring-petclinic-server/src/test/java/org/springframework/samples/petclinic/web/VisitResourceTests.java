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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.samples.petclinic.model.Pet;
import org.springframework.samples.petclinic.model.Visit;
import org.springframework.samples.petclinic.service.ClinicService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(VisitResource.class)
class VisitResourceTests {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private ClinicService clinicService;

    @Test
    void shouldGetVisitsForPet() throws Exception {
        Pet pet = new Pet();
        pet.setId(7);
        Visit visit = new Visit();
        visit.setId(1);
        visit.setDate(LocalDate.of(2013, 1, 1));
        visit.setDescription("rabies shot");
        pet.addVisit(visit);

        given(clinicService.findPetById(7)).willReturn(pet);

        mvc.perform(get("/owners/6/pets/7/visits").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].date").value("2013-01-01"))
            .andExpect(jsonPath("$[0].description").value("rabies shot"));
    }

    @Test
    void shouldCreateVisitForPet() throws Exception {
        Pet pet = new Pet();
        pet.setId(7);
        given(clinicService.findPetById(7)).willReturn(pet);

        mvc.perform(post("/owners/6/pets/7/visits")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"date\":\"2026-12-30\",\"description\":\"annual checkup\"}"))
            .andExpect(status().isNoContent());
    }

}

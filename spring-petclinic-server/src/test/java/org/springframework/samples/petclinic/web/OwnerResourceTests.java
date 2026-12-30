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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.samples.petclinic.model.Owner;
import org.springframework.samples.petclinic.service.ClinicService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(OwnerResource.class)
class OwnerResourceTests {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private ClinicService clinicService;

    @Test
    void shouldGetAllOwners() throws Exception {
        Owner george = createOwner();
        given(clinicService.findAll()).willReturn(List.of(george));

        mvc.perform(get("/owners/list").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(1))
            .andExpect(jsonPath("$[0].firstName").value("George"))
            .andExpect(jsonPath("$[0].lastName").value("Franklin"));
    }

    @Test
    void shouldGetOwnerById() throws Exception {
        given(clinicService.findOwnerById(1)).willReturn(createOwner());

        mvc.perform(get("/owners/1").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.firstName").value("George"))
            .andExpect(jsonPath("$.telephone").value("6085551023"));
    }

    @Test
    void shouldReturnNotFoundWhenOwnerMissing() throws Exception {
        given(clinicService.findOwnerById(99)).willReturn(null);

        mvc.perform(get("/owners/99").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNotFound());
    }

    @Test
    void shouldCreateValidOwner() throws Exception {
        mvc.perform(post("/owners")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"firstName\":\"George\",\"lastName\":\"Franklin\",\"address\":\"110 W. Liberty St.\",\"city\":\"Madison\",\"telephone\":\"6085551023\"}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.firstName").value("George"));
    }

    @Test
    void shouldRejectOwnerWithInvalidTelephone() throws Exception {
        mvc.perform(post("/owners")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"firstName\":\"George\",\"lastName\":\"Franklin\",\"address\":\"110 W. Liberty St.\",\"city\":\"Madison\",\"telephone\":\"123\"}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void shouldUpdateOwner() throws Exception {
        given(clinicService.findOwnerById(1)).willReturn(createOwner());

        mvc.perform(put("/owners/1")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"firstName\":\"George\",\"lastName\":\"Franklin\",\"address\":\"112 W. Liberty St.\",\"city\":\"Madison\",\"telephone\":\"6085551023\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.address").value("112 W. Liberty St."));
    }

    private Owner createOwner() {
        Owner owner = new Owner();
        owner.setId(1);
        owner.setFirstName("George");
        owner.setLastName("Franklin");
        owner.setAddress("110 W. Liberty St.");
        owner.setCity("Madison");
        owner.setTelephone("6085551023");
        return owner;
    }

}

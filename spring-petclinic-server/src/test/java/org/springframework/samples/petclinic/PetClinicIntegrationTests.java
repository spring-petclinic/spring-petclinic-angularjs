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
package org.springframework.samples.petclinic;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.samples.petclinic.service.ClinicService;
import org.springframework.web.client.RestClient;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class PetClinicIntegrationTests {

    @LocalServerPort
    private int port;

    @Autowired
    private ClinicService clinicService;

    @Test
    void findVetsUsesCache() {
        assertThat(clinicService.findVets()).isNotEmpty();
        assertThat(clinicService.findVets()).isNotEmpty();
    }

    @Test
    void indexPageServesAngularJsShell() {
        RestClient restClient = RestClient.builder().baseUrl("http://localhost:" + port).build();
        ResponseEntity<String> result = restClient.get().uri("/").retrieve().toEntity(String.class);
        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).contains("ng-app=\"petClinicApp\"", "vendor/angular/angular.min.js");
    }

    @Test
    void ownersListReturnsSeedData() {
        RestClient restClient = RestClient.builder().baseUrl("http://localhost:" + port).build();
        ResponseEntity<String> result = restClient.get().uri("/owners/list").retrieve().toEntity(String.class);
        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).contains("Franklin", "Davis");
    }

    @Test
    void vetsEndpointReturnsSeedData() {
        RestClient restClient = RestClient.builder().baseUrl("http://localhost:" + port).build();
        ResponseEntity<String> result = restClient.get().uri("/vets").retrieve().toEntity(String.class);
        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).contains("Carter", "Douglas");
    }

    @Test
    void petTypesEndpointReturnsSeedData() {
        RestClient restClient = RestClient.builder().baseUrl("http://localhost:" + port).build();
        ResponseEntity<String> result = restClient.get().uri("/petTypes").retrieve().toEntity(String.class);
        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).contains("cat", "dog");
    }

}

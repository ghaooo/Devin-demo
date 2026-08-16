/*
 * Copyright 2016 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.springframework.samples.petclinic.rest.controller;

import org.junit.jupiter.api.Test;
import org.springframework.samples.petclinic.model.Owner;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test class for {@link BindingErrorsResponse}
 */
class BindingErrorsResponseTests {

    @Test
    void testNoErrorsWhenNoIdIsSpecified() {
        assertThat(new BindingErrorsResponse().toJSON()).isEqualTo("[]");
    }

    @Test
    void testErrorWhenOnlyBodyIdIsSpecified() {
        BindingErrorsResponse response = new BindingErrorsResponse(3);

        assertThat(response.toJSON())
            .contains("\"fieldValue\":\"3\"")
            .contains("\"errorMessage\":\"must not be specified\"");
    }

    @Test
    void testErrorWhenBodyIdDoesNotMatchPathId() {
        BindingErrorsResponse response = new BindingErrorsResponse(1, 2);

        assertThat(response.toJSON())
            .contains("\"objectName\":\"body\"")
            .contains("\"fieldName\":\"id\"")
            .contains("\"errorMessage\":\"does not match pathId: 1\"");
    }

    @Test
    void testNoErrorWhenBodyIdMatchesPathId() {
        assertThat(new BindingErrorsResponse(2, 2).toJSON()).isEqualTo("[]");
    }

    @Test
    void testAddAllErrorsCopiesFieldErrors() {
        BindingResult bindingResult = new BeanPropertyBindingResult(new Owner(), "owner");
        bindingResult.rejectValue("firstName", "required", "must not be empty");

        BindingErrorsResponse response = new BindingErrorsResponse();
        response.addAllErrors(bindingResult);

        assertThat(response.toJSON())
            .contains("\"objectName\":\"owner\"")
            .contains("\"fieldName\":\"firstName\"")
            .contains("\"errorMessage\":\"must not be empty\"");
        assertThat(response.toString()).contains("fieldName=firstName");
    }
}

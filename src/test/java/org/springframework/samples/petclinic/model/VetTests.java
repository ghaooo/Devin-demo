/*
 * Copyright 2002-2013 the original author or authors.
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

package org.springframework.samples.petclinic.model;

import java.util.HashSet;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test class for {@link Vet}
 */
class VetTests {

    private Vet vet;

    private Specialty radiology;

    private Specialty dentistry;

    private static Specialty specialty(int id, String name) {
        Specialty specialty = new Specialty();
        specialty.setId(id);
        specialty.setName(name);
        return specialty;
    }

    @BeforeEach
    void setup() {
        vet = new Vet();
        vet.setId(1);
        vet.setFirstName("James");
        vet.setLastName("Carter");

        radiology = specialty(1, "radiology");
        dentistry = specialty(2, "dentistry");
    }

    @Test
    void testAddSpecialtyKeepsSpecialtiesSortedByName() {
        vet.addSpecialty(radiology);
        vet.addSpecialty(dentistry);

        assertThat(vet.getNrOfSpecialties()).isEqualTo(2);
        assertThat(vet.getSpecialties()).containsExactly(dentistry, radiology);
        assertThat(vet.getSpecialties()).isUnmodifiable();
    }

    @Test
    void testClearSpecialties() {
        vet.setSpecialties(List.of(radiology, dentistry));

        vet.clearSpecialties();

        assertThat(vet.getNrOfSpecialties()).isZero();
        assertThat(vet.getSpecialties()).isEmpty();
    }

    @Test
    void testSetSpecialtiesInternalReplacesSpecialties() {
        vet.setSpecialtiesInternal(new HashSet<>(List.of(radiology)));

        assertThat(vet.getSpecialtiesInternal()).containsExactly(radiology);
    }
}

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

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test class for {@link Pet}
 */
class PetTests {

    private Pet pet;

    private Visit older;

    private Visit newer;

    private static Visit visit(int id, LocalDate date) {
        Visit visit = new Visit();
        visit.setId(id);
        visit.setDate(date);
        return visit;
    }

    @BeforeEach
    void setup() {
        pet = new Pet();
        pet.setId(1);
        pet.setName("Leo");
        pet.setBirthDate(LocalDate.of(2010, 9, 7));

        older = visit(1, LocalDate.of(2020, 1, 1));
        newer = visit(2, LocalDate.of(2021, 1, 1));
    }

    @Test
    void testAddVisitSetsPetAndSortsVisitsByDateDescending() {
        pet.addVisit(older);
        pet.addVisit(newer);

        assertThat(older.getPet()).isSameAs(pet);
        assertThat(pet.getVisits()).containsExactly(newer, older);
        assertThat(pet.getVisits()).isUnmodifiable();
    }

    @Test
    void testSetVisitsReplacesVisits() {
        pet.addVisit(older);
        pet.setVisits(List.of(newer));

        assertThat(pet.getVisits()).containsExactly(newer);
    }

    @Test
    void testSetVisitsInternalReplacesVisits() {
        pet.setVisitsInternal(new HashSet<>(List.of(older)));

        assertThat(pet.getVisitsInternal()).containsExactly(older);
    }
}

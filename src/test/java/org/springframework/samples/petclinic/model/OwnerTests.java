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
 * Test class for {@link Owner}
 */
class OwnerTests {

    private Owner owner;

    private Pet leo;

    private Pet basil;

    private static Pet pet(Integer id, String name) {
        Pet pet = new Pet();
        pet.setId(id);
        pet.setName(name);
        return pet;
    }

    @BeforeEach
    void setup() {
        owner = new Owner();
        owner.setId(1);
        owner.setFirstName("George");
        owner.setLastName("Franklin");
        owner.setAddress("110 W. Liberty St.");
        owner.setCity("Madison");
        owner.setTelephone("6085551023");

        leo = pet(1, "Leo");
        basil = pet(2, "Basil");
        owner.setPets(List.of(leo, basil));
    }

    @Test
    void testAddPetSetsOwnerAndKeepsPetsSorted() {
        Owner emptyOwner = new Owner();
        emptyOwner.addPet(basil);
        emptyOwner.addPet(leo);

        assertThat(basil.getOwner()).isSameAs(emptyOwner);
        assertThat(emptyOwner.getPets()).containsExactly(basil, leo);
    }

    @Test
    void testGetPetsIsUnmodifiable() {
        assertThat(owner.getPets()).containsExactly(basil, leo);
        assertThat(owner.getPets()).isUnmodifiable();
    }

    @Test
    void testGetPetByNameIsCaseInsensitive() {
        assertThat(owner.getPet("leo")).isSameAs(leo);
        assertThat(owner.getPet("BASIL")).isSameAs(basil);
        assertThat(owner.getPet("Milo")).isNull();
    }

    @Test
    void testGetPetByNameIgnoringNewPets() {
        Pet newPet = pet(null, "Milo");
        owner.addPet(newPet);

        assertThat(owner.getPet("Milo", false)).isSameAs(newPet);
        assertThat(owner.getPet("Milo", true)).isNull();
        assertThat(owner.getPet("Leo", true)).isSameAs(leo);
    }

    @Test
    void testGetPetById() {
        assertThat(owner.getPet(2)).isSameAs(basil);
        assertThat(owner.getPet(99)).isNull();
    }

    @Test
    void testSetPetsInternalReplacesPets() {
        owner.setPetsInternal(new HashSet<>(List.of(leo)));

        assertThat(owner.getPetsInternal()).containsExactly(leo);
    }

    @Test
    void testToStringContainsOwnerFields() {
        assertThat(owner.toString())
            .contains("Franklin")
            .contains("George")
            .contains("110 W. Liberty St.")
            .contains("Madison")
            .contains("6085551023");
    }
}

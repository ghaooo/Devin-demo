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

package org.springframework.samples.petclinic.util;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.orm.ObjectRetrievalFailureException;
import org.springframework.samples.petclinic.model.PetType;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/**
 * Test class for {@link EntityUtils}
 */
class EntityUtilsTests {

    private static PetType petType(int id, String name) {
        PetType petType = new PetType();
        petType.setId(id);
        petType.setName(name);
        return petType;
    }

    @Test
    void testGetByIdReturnsMatchingEntity() {
        PetType cat = petType(1, "cat");
        PetType dog = petType(2, "dog");

        assertThat(EntityUtils.getById(List.of(cat, dog), PetType.class, 2)).isSameAs(dog);
    }

    @Test
    void testGetByIdThrowsWhenIdIsUnknown() {
        List<PetType> petTypes = List.of(petType(1, "cat"));

        assertThatExceptionOfType(ObjectRetrievalFailureException.class)
            .isThrownBy(() -> EntityUtils.getById(petTypes, PetType.class, 99));
    }

    @Test
    void testGetByIdThrowsWhenCollectionIsEmpty() {
        assertThatExceptionOfType(ObjectRetrievalFailureException.class)
            .isThrownBy(() -> EntityUtils.getById(List.<PetType>of(), PetType.class, 1));
    }
}

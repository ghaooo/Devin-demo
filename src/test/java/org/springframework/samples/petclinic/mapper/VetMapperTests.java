/*
 * Copyright 2016-2017 the original author or authors.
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

package org.springframework.samples.petclinic.mapper;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.samples.petclinic.model.Specialty;
import org.springframework.samples.petclinic.model.Vet;
import org.springframework.samples.petclinic.rest.dto.SpecialtyDto;
import org.springframework.samples.petclinic.rest.dto.VetDto;
import org.springframework.samples.petclinic.rest.dto.VetFieldsDto;
import org.springframework.samples.petclinic.service.clinicService.ApplicationTestConfig;
import org.springframework.test.context.ContextConfiguration;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test class for {@link VetMapper}
 */
@SpringBootTest
@ContextConfiguration(classes = ApplicationTestConfig.class)
class VetMapperTests {

    @Autowired
    private VetMapper vetMapper;

    private static Specialty specialty(int id, String name) {
        Specialty specialty = new Specialty();
        specialty.setId(id);
        specialty.setName(name);
        return specialty;
    }

    private static SpecialtyDto specialtyDto(int id, String name) {
        SpecialtyDto specialtyDto = new SpecialtyDto();
        specialtyDto.setId(id);
        specialtyDto.setName(name);
        return specialtyDto;
    }

    private static Vet vet() {
        Vet vet = new Vet();
        vet.setId(1);
        vet.setFirstName("James");
        vet.setLastName("Carter");
        vet.addSpecialty(specialty(1, "radiology"));
        return vet;
    }

    @Test
    void testToVetDtoIncludesSpecialties() {
        VetDto vetDto = vetMapper.toVetDto(vet());

        assertThat(vetDto.getId()).isEqualTo(1);
        assertThat(vetDto.getFirstName()).isEqualTo("James");
        assertThat(vetDto.getLastName()).isEqualTo("Carter");
        assertThat(vetDto.getSpecialties()).extracting(SpecialtyDto::getName).containsExactly("radiology");
    }

    @Test
    void testToVetFromDtoIncludesSpecialties() {
        VetDto vetDto = new VetDto();
        vetDto.setId(2);
        vetDto.setFirstName("Helen");
        vetDto.setLastName("Leary");
        vetDto.setSpecialties(List.of(specialtyDto(1, "radiology")));

        Vet vet = vetMapper.toVet(vetDto);

        assertThat(vet.getId()).isEqualTo(2);
        assertThat(vet.getFirstName()).isEqualTo("Helen");
        assertThat(vet.getSpecialties()).extracting(Specialty::getName).containsExactly("radiology");
    }

    @Test
    void testToVetFromFieldsDtoIgnoresId() {
        VetFieldsDto vetFieldsDto = new VetFieldsDto();
        vetFieldsDto.setFirstName("Linda");
        vetFieldsDto.setLastName("Douglas");
        vetFieldsDto.setSpecialties(List.of(specialtyDto(2, "dentistry")));

        Vet vet = vetMapper.toVet(vetFieldsDto);

        assertThat(vet.getId()).isNull();
        assertThat(vet.getLastName()).isEqualTo("Douglas");
        assertThat(vet.getSpecialties()).extracting(Specialty::getName).containsExactly("dentistry");
    }

    @Test
    void testToVetDtosMapsEveryVet() {
        assertThat(vetMapper.toVetDtos(List.of(vet()))).extracting(VetDto::getLastName).containsExactly("Carter");
    }

    @Test
    void testNullInputsMapToNull() {
        assertThat(vetMapper.toVetDto(null)).isNull();
        assertThat(vetMapper.toVet((VetDto) null)).isNull();
        assertThat(vetMapper.toVet((VetFieldsDto) null)).isNull();
        assertThat(vetMapper.toVetDtos(null)).isNull();
    }
}

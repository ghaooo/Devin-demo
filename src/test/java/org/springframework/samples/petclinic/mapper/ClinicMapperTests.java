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

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.samples.petclinic.model.Owner;
import org.springframework.samples.petclinic.model.Pet;
import org.springframework.samples.petclinic.model.PetType;
import org.springframework.samples.petclinic.model.Specialty;
import org.springframework.samples.petclinic.model.Visit;
import org.springframework.samples.petclinic.rest.dto.OwnerDto;
import org.springframework.samples.petclinic.rest.dto.OwnerFieldsDto;
import org.springframework.samples.petclinic.rest.dto.PetDto;
import org.springframework.samples.petclinic.rest.dto.PetFieldsDto;
import org.springframework.samples.petclinic.rest.dto.PetTypeDto;
import org.springframework.samples.petclinic.rest.dto.PetTypeFieldsDto;
import org.springframework.samples.petclinic.rest.dto.SpecialtyDto;
import org.springframework.samples.petclinic.rest.dto.VisitDto;
import org.springframework.samples.petclinic.rest.dto.VisitFieldsDto;
import org.springframework.samples.petclinic.service.clinicService.ApplicationTestConfig;
import org.springframework.test.context.ContextConfiguration;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test class for the {@link OwnerMapper}, {@link PetMapper}, {@link PetTypeMapper},
 * {@link SpecialtyMapper} and {@link VisitMapper} mappers.
 */
@SpringBootTest
@ContextConfiguration(classes = ApplicationTestConfig.class)
class ClinicMapperTests {

    @Autowired
    private OwnerMapper ownerMapper;

    @Autowired
    private PetMapper petMapper;

    @Autowired
    private PetTypeMapper petTypeMapper;

    @Autowired
    private SpecialtyMapper specialtyMapper;

    @Autowired
    private VisitMapper visitMapper;

    private static PetType petType() {
        PetType petType = new PetType();
        petType.setId(1);
        petType.setName("cat");
        return petType;
    }

    private static Pet pet() {
        Pet pet = new Pet();
        pet.setId(1);
        pet.setName("Leo");
        pet.setBirthDate(LocalDate.of(2010, 9, 7));
        pet.setType(petType());
        return pet;
    }

    private static Owner owner() {
        Owner owner = new Owner();
        owner.setId(1);
        owner.setFirstName("George");
        owner.setLastName("Franklin");
        owner.setAddress("110 W. Liberty St.");
        owner.setCity("Madison");
        owner.setTelephone("6085551023");
        owner.addPet(pet());
        return owner;
    }

    @Test
    void testOwnerRoundTrip() {
        OwnerDto ownerDto = ownerMapper.toOwnerDto(owner());

        assertThat(ownerDto.getCity()).isEqualTo("Madison");
        assertThat(ownerDto.getPets()).extracting(PetDto::getName).containsExactly("Leo");

        Owner owner = ownerMapper.toOwner(ownerDto);

        assertThat(owner.getId()).isEqualTo(1);
        assertThat(owner.getTelephone()).isEqualTo("6085551023");
    }

    @Test
    void testOwnerCollectionsAreMapped() {
        assertThat(ownerMapper.toOwnerDtoCollection(List.of(owner()))).extracting(OwnerDto::getLastName)
            .containsExactly("Franklin");
        assertThat(ownerMapper.toOwners(List.of(ownerMapper.toOwnerDto(owner())))).extracting(Owner::getLastName)
            .containsExactly("Franklin");
    }

    @Test
    void testOwnerNullInputsMapToNull() {
        assertThat(ownerMapper.toOwnerDto(null)).isNull();
        assertThat(ownerMapper.toOwner((OwnerDto) null)).isNull();
        assertThat(ownerMapper.toOwner((OwnerFieldsDto) null)).isNull();
        assertThat(ownerMapper.toOwnerDtoCollection(null)).isNull();
        assertThat(ownerMapper.toOwners(null)).isNull();
    }

    @Test
    void testPetRoundTrip() {
        PetDto petDto = petMapper.toPetDto(pet());

        assertThat(petDto.getName()).isEqualTo("Leo");
        assertThat(petDto.getType().getName()).isEqualTo("cat");

        Pet pet = petMapper.toPet(petDto);

        assertThat(pet.getBirthDate()).isEqualTo(LocalDate.of(2010, 9, 7));
        assertThat(pet.getType().getName()).isEqualTo("cat");
    }

    @Test
    void testPetCollectionsAreMapped() {
        assertThat(petMapper.toPetsDto(List.of(pet()))).extracting(PetDto::getName).containsExactly("Leo");
        assertThat(petMapper.toPets(List.of(petMapper.toPetDto(pet())))).extracting(Pet::getName)
            .containsExactly("Leo");
        assertThat(petMapper.toPetTypeDtos(List.of(petType()))).extracting(PetTypeDto::getName).containsExactly("cat");
    }

    @Test
    void testPetNullInputsMapToNull() {
        assertThat(petMapper.toPetDto(null)).isNull();
        assertThat(petMapper.toPet((PetDto) null)).isNull();
        assertThat(petMapper.toPet((PetFieldsDto) null)).isNull();
        assertThat(petMapper.toPetsDto(null)).isNull();
        assertThat(petMapper.toPets(null)).isNull();
        assertThat(petMapper.toPetType(null)).isNull();
        assertThat(petMapper.toPetTypeDto(null)).isNull();
        assertThat(petMapper.toPetTypeDtos(null)).isNull();
    }

    @Test
    void testPetTypeRoundTrip() {
        PetTypeDto petTypeDto = petTypeMapper.toPetTypeDto(petType());
        assertThat(petTypeDto.getName()).isEqualTo("cat");

        assertThat(petTypeMapper.toPetType(petTypeDto).getId()).isEqualTo(1);
        assertThat(petTypeMapper.toPetTypeFieldsDto(petType()).getName()).isEqualTo("cat");
        assertThat(petTypeMapper.toPetTypeDtos(List.of(petType()))).extracting(PetTypeDto::getName)
            .containsExactly("cat");
    }

    @Test
    void testPetTypeNullInputsMapToNull() {
        assertThat(petTypeMapper.toPetTypeDto(null)).isNull();
        assertThat(petTypeMapper.toPetType((PetTypeDto) null)).isNull();
        assertThat(petTypeMapper.toPetType((PetTypeFieldsDto) null)).isNull();
        assertThat(petTypeMapper.toPetTypeFieldsDto(null)).isNull();
        assertThat(petTypeMapper.toPetTypeDtos(null)).isNull();
    }

    @Test
    void testSpecialtyRoundTrip() {
        Specialty specialty = new Specialty();
        specialty.setId(1);
        specialty.setName("radiology");

        SpecialtyDto specialtyDto = specialtyMapper.toSpecialtyDto(specialty);
        assertThat(specialtyDto.getName()).isEqualTo("radiology");

        assertThat(specialtyMapper.toSpecialty(specialtyDto).getId()).isEqualTo(1);
        assertThat(specialtyMapper.toSpecialtyDtos(List.of(specialty))).extracting(SpecialtyDto::getName)
            .containsExactly("radiology");
        assertThat(specialtyMapper.toSpecialtys(List.of(specialtyDto))).extracting(Specialty::getName)
            .containsExactly("radiology");
    }

    @Test
    void testSpecialtyNullInputsMapToNull() {
        assertThat(specialtyMapper.toSpecialtyDto(null)).isNull();
        assertThat(specialtyMapper.toSpecialty(null)).isNull();
        assertThat(specialtyMapper.toSpecialtyDtos(null)).isNull();
        assertThat(specialtyMapper.toSpecialtys(null)).isNull();
    }

    @Test
    void testVisitRoundTrip() {
        Visit visit = new Visit();
        visit.setId(1);
        visit.setDate(LocalDate.of(2020, 1, 1));
        visit.setDescription("rabies shot");
        visit.setPet(pet());

        VisitDto visitDto = visitMapper.toVisitDto(visit);
        assertThat(visitDto.getDescription()).isEqualTo("rabies shot");

        assertThat(visitMapper.toVisit(visitDto).getDate()).isEqualTo(LocalDate.of(2020, 1, 1));
        assertThat(visitMapper.toVisitsDto(List.of(visit))).extracting(VisitDto::getDescription)
            .containsExactly("rabies shot");
    }

    @Test
    void testVisitNullInputsMapToNull() {
        assertThat(visitMapper.toVisitDto(null)).isNull();
        assertThat(visitMapper.toVisit((VisitDto) null)).isNull();
        assertThat(visitMapper.toVisit((VisitFieldsDto) null)).isNull();
        assertThat(visitMapper.toVisitsDto(null)).isNull();
    }
}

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
import org.springframework.samples.petclinic.model.Role;
import org.springframework.samples.petclinic.model.User;
import org.springframework.samples.petclinic.rest.dto.RoleDto;
import org.springframework.samples.petclinic.rest.dto.UserDto;
import org.springframework.samples.petclinic.service.clinicService.ApplicationTestConfig;
import org.springframework.test.context.ContextConfiguration;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test class for {@link UserMapper}
 */
@SpringBootTest
@ContextConfiguration(classes = ApplicationTestConfig.class)
class UserMapperTests {

    @Autowired
    private UserMapper userMapper;

    private static RoleDto roleDto(String name) {
        RoleDto roleDto = new RoleDto();
        roleDto.setName(name);
        return roleDto;
    }

    private static User user() {
        User user = new User();
        user.setUsername("vet1");
        user.setPassword("secret");
        user.setEnabled(true);
        user.addRole("OWNER_ADMIN");
        return user;
    }

    @Test
    void testToUserDtoIncludesRoles() {
        UserDto userDto = userMapper.toUserDto(user());

        assertThat(userDto.getUsername()).isEqualTo("vet1");
        assertThat(userDto.getEnabled()).isTrue();
        assertThat(userDto.getRoles()).extracting(RoleDto::getName).containsExactly("OWNER_ADMIN");
    }

    @Test
    void testToUserIncludesRoles() {
        UserDto userDto = new UserDto();
        userDto.setUsername("vet2");
        userDto.setPassword("secret");
        userDto.setEnabled(false);
        userDto.setRoles(List.of(roleDto("VET_ADMIN")));

        User user = userMapper.toUser(userDto);

        assertThat(user.getUsername()).isEqualTo("vet2");
        assertThat(user.getEnabled()).isFalse();
        assertThat(user.getRoles()).extracting(Role::getName).containsExactly("VET_ADMIN");
    }

    @Test
    void testToRoleIgnoresIdAndUser() {
        Role role = userMapper.toRole(roleDto("VET_ADMIN"));

        assertThat(role.getName()).isEqualTo("VET_ADMIN");
        assertThat(role.getId()).isNull();
        assertThat(role.getUser()).isNull();
    }

    @Test
    void testRoleCollectionsAreMapped() {
        Role role = new Role();
        role.setName("OWNER_ADMIN");

        assertThat(userMapper.toRoleDtos(List.of(role))).extracting(RoleDto::getName).containsExactly("OWNER_ADMIN");
        assertThat(userMapper.toRoles(List.of(roleDto("VET_ADMIN")))).extracting(Role::getName)
            .containsExactly("VET_ADMIN");
    }

    @Test
    void testNullInputsMapToNull() {
        assertThat(userMapper.toUserDto(null)).isNull();
        assertThat(userMapper.toUser(null)).isNull();
        assertThat(userMapper.toRole(null)).isNull();
        assertThat(userMapper.toRoleDto(null)).isNull();
        assertThat(userMapper.toRoleDtos(null)).isNull();
        assertThat(userMapper.toRoles(null)).isNull();
    }
}

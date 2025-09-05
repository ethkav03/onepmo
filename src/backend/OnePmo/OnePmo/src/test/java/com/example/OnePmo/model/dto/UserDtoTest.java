package com.example.OnePmo.model.dto;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
public class UserDtoTest {

    @AfterEach
    void tearDown() {
    }

    @Test
    public void testUserDto_Builder() {
        String picture = "url";
        List<String> departmentNames = Arrays.asList("IT", "HR");

        // Given a UserDto created with the builder
        UserDto userDto = UserDto.builder()
                .id(1L)
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .picture(picture)
                .departmentNames(departmentNames)
                .companyId(101L)
                .admin(true)
                .build();

        // Then assert the values are correct
        assertThat(userDto.getId()).isEqualTo(1L);
        assertThat(userDto.getFirstName()).isEqualTo("John");
        assertThat(userDto.getLastName()).isEqualTo("Doe");
        assertThat(userDto.getEmail()).isEqualTo("john.doe@example.com");
        assertThat(userDto.getPicture()).isEqualTo("url");
        assertThat(userDto.getDepartmentNames()).containsExactly("IT", "HR");
        assertThat(userDto.getCompanyId()).isEqualTo(101L);
        assertThat(userDto.isAdmin()).isTrue();
    }

    @Test
    public void testUserDto_Constructor() {
        List<String> departmentNames = Arrays.asList("IT", "HR");

        // Given a UserDto created with the constructor
        UserDto userDto = new UserDto(1L, "John", "Doe", "john.doe@example.com", null, departmentNames, 101L, true);

        // Then assert the values are correct
        assertThat(userDto.getId()).isEqualTo(1L);
        assertThat(userDto.getFirstName()).isEqualTo("John");
        assertThat(userDto.getLastName()).isEqualTo("Doe");
        assertThat(userDto.getEmail()).isEqualTo("john.doe@example.com");
        assertThat(userDto.getPicture()).isNull();
        assertThat(userDto.getDepartmentNames()).containsExactly("IT", "HR");
        assertThat(userDto.getCompanyId()).isEqualTo(101L);
        assertThat(userDto.isAdmin()).isTrue();
    }

    @Test
    public void testUserDto_Setters() {
        String picture = "url";
        List<String> departmentNames = List.of("IT");

        // Given a UserDto created with no-args constructor
        UserDto userDto = new UserDto();

        // When setting values
        userDto.setId(2L);
        userDto.setFirstName("Jane");
        userDto.setLastName("Smith");
        userDto.setEmail("jane.smith@example.com");
        userDto.setPicture(picture);
        userDto.setDepartmentNames(departmentNames);
        userDto.setCompanyId(102L);
        userDto.setAdmin(false);

        // Then assert the values are correct
        assertThat(userDto.getId()).isEqualTo(2L);
        assertThat(userDto.getFirstName()).isEqualTo("Jane");
        assertThat(userDto.getLastName()).isEqualTo("Smith");
        assertThat(userDto.getEmail()).isEqualTo("jane.smith@example.com");
        assertThat(userDto.getPicture()).isEqualTo("url");
        assertThat(userDto.getDepartmentNames()).containsExactly("IT");
        assertThat(userDto.getCompanyId()).isEqualTo(102L);
        assertThat(userDto.isAdmin()).isFalse();
    }
}

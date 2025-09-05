package com.example.OnePmo.model.entity;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
public class UserTest {

    @AfterEach
    void tearDown() {
    }

    @Test
    public void testUser_Constructor() {
        // Given a User object created using the constructor
        User user = new User("John", "Doe", "john.doe@example.com");

        // Then assert the values are correct
        assertThat(user.getFirstName()).isEqualTo("John");
        assertThat(user.getLastName()).isEqualTo("Doe");
        assertThat(user.getEmail()).isEqualTo("john.doe@example.com");
    }

    @Test
    public void testUser_Builder() {
        String picture = "url";
        List<String> departmentNames = Arrays.asList("IT", "HR");
        Company company = new Company();

        // Given a User created with the builder
        User user = User.builder()
                .id(1L)
                .firstName("Jane")
                .lastName("Doe")
                .email("jane.doe@example.com")
                .picture(picture)
                .departmentNames(departmentNames)
                .companyId(company.getId())
                .admin(true)
                .build();

        // Then assert the values are correct
        assertThat(user.getId()).isEqualTo(1L);
        assertThat(user.getFirstName()).isEqualTo("Jane");
        assertThat(user.getLastName()).isEqualTo("Doe");
        assertThat(user.getEmail()).isEqualTo("jane.doe@example.com");
        assertThat(user.getPicture()).isEqualTo("url");
        assertThat(user.getDepartmentNames()).containsExactly("IT", "HR");
        assertThat(user.getCompanyId()).isEqualTo(company.getId());
        assertThat(user.isAdmin()).isTrue();
    }

    @Test
    public void testUser_Setters() {
        String picture = "url";
        List<String> departmentNames = Arrays.asList("IT", "HR");

        // Given a User created with no args constructor
        User user = new User();

        // When setting new values
        user.setId(1L);
        user.setFirstName("New FName");
        user.setLastName("New LName");
        user.setEmail("new.email@example.com");
        user.setPicture(picture);
        user.setDepartmentNames(departmentNames);
        user.setAdmin(true);

        // Then assert the new values are correct
        assertThat(user.getId()).isEqualTo(1L);
        assertThat(user.getFirstName()).isEqualTo("New FName");
        assertThat(user.getLastName()).isEqualTo("New LName");
        assertThat(user.getEmail()).isEqualTo("new.email@example.com");
        assertThat(user.getPicture()).isEqualTo("url");
        assertThat(user.getDepartmentNames()).isEqualTo(departmentNames);
        assertThat(user.getCompanyId()).isNull();
        assertThat(user.isAdmin()).isTrue();
    }

}

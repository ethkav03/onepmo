package com.example.OnePmo.model.entity;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
public class DepartmentTest {

    @AfterEach
    void tearDown() {
    }

    @Test
    public void testDepartment_Builder() {
        Company company = new Company();
        company.setName("Test Company");

        // Given a Department created with the builder
        Department department = Department.builder()
                .id(1L)
                .name("HR")
                .company(company)
                .build();

        // Then assert the values are correct
        assertThat(department.getId()).isEqualTo(1L);
        assertThat(department.getName()).isEqualTo("HR");
        assertThat(department.getCompany().getName()).isEqualTo("Test Company");
    }

    @Test
    public void testDepartment_Constructor() {
        Company company = new Company();
        company.setName("Test Company");

        // Given a Department created with the constructor
        Department department = new Department("Marketing");
        department.setCompany(company);

        // Then assert the values are correct
        assertThat(department.getName()).isEqualTo("Marketing");
        assertThat(department.getCompany().getName()).isEqualTo("Test Company");
    }

    @Test
    public void testDepartment_NoArgsConstructorAndSetters() {
        Company company = new Company();
        company.setName("Updated Company");

        // Given a Department created with default constructor
        Department department = new Department();

        // When setting the new values
        department.setId(1L);
        department.setName("Finance");
        department.setCompany(company);

        // Then assert the new values are correct
        assertThat(department.getId()).isEqualTo(1L);
        assertThat(department.getName()).isEqualTo("Finance");
        assertThat(department.getCompany().getName()).isEqualTo("Updated Company");
    }
}

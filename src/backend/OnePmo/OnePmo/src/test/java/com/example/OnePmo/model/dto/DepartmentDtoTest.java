package com.example.OnePmo.model.dto;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
public class DepartmentDtoTest {

    @AfterEach
    void tearDown() {
    }

    @Test
    public void departmentDto_Builder() {

        // Given a DepartmentDto created with the builder
        DepartmentDto departmentDto = DepartmentDto.builder()
                .id(1L)
                .name("HR")
                .companyId(2L)
                .build();

        // Then assert the values are correct
        assertThat(departmentDto.getId()).isEqualTo(1L);
        assertThat(departmentDto.getName()).isEqualTo("HR");
        assertThat(departmentDto.getCompanyId()).isEqualTo(2L);
    }

    @Test
    public void departmentDto_Constructor() {
        CompanyDto companyDto = new CompanyDto();
        companyDto.setName("Test Company");

        // Given a DepartmentDto created using the constructor
        DepartmentDto departmentDto = new DepartmentDto(1L, "HR", 2L);

        // Then assert the values are correct
        assertThat(departmentDto.getId()).isEqualTo(1L);
        assertThat(departmentDto.getName()).isEqualTo("HR");
        assertThat(departmentDto.getCompanyId()).isEqualTo(2L);
    }

    @Test
    public void departmentDto_NoArgsConstructorAndSetters() {
        CompanyDto companyDto = new CompanyDto();
        companyDto.setName("Updated Company");

        // Given a DepartmentDto created with no args constructor
        DepartmentDto departmentDto = new DepartmentDto();

        // When setting new values
        departmentDto.setId(1L);
        departmentDto.setName("Marketing");
        departmentDto.setCompanyId(2L);

        // Then assert the new values are correct
        assertThat(departmentDto.getId()).isEqualTo(1L);
        assertThat(departmentDto.getName()).isEqualTo("Marketing");
        assertThat(departmentDto.getCompanyId()).isEqualTo(2L);
    }
}

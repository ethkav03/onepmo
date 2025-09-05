package com.example.OnePmo.model.dto;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
public class CompanyDtoTest {

    @AfterEach
    void tearDown() {
    }

    @Test
    public void companyDto_Builder() {
        // Given a CompanyDto built by the builder
        List<String> departments = Arrays.asList("HR", "IT");
        List<Long> members = Arrays.asList(101L, 102L);
        List<Long> projectIds = Arrays.asList(201L, 202L);

        CompanyDto companyDto = CompanyDto.builder()
                .id(1L)
                .name("Test Company")
                .departmentNames(departments)
                .members(members)
                .projectIds(projectIds)
                .build();

        // Then assert the values are correct
        assertThat(companyDto.getId()).isEqualTo(1L);
        assertThat(companyDto.getName()).isEqualTo("Test Company");
        assertThat(companyDto.getDepartmentNames()).isEqualTo(departments);
        assertThat(companyDto.getMembers()).isEqualTo(members);
        assertThat(companyDto.getProjectIds()).isEqualTo(projectIds);
    }

    @Test
    public void companyDto_Constructor() {
        // Given a CompanyDto built by the builder
        List<String> departments = Arrays.asList("HR", "IT");
        List<Long> members = Arrays.asList(101L, 102L);
        List<Long> projectIds = Arrays.asList(201L, 202L);

        CompanyDto companyDto = new CompanyDto(1L, "Test Company", departments, projectIds, members);

        // Then assert the values are correct
        assertThat(companyDto.getId()).isEqualTo(1L);
        assertThat(companyDto.getName()).isEqualTo("Test Company");
        assertThat(companyDto.getDepartmentNames()).isEqualTo(departments);
        assertThat(companyDto.getProjectIds()).isEqualTo(projectIds);
        assertThat(companyDto.getMembers()).isEqualTo(members);
    }

    @Test
    public void companyDto_Setters() {
        // Given a CompanyDto created with no args constructor
        CompanyDto companyDto = new CompanyDto();


        // When setting values
        companyDto.setId(1L);
        companyDto.setName("New Company");
        companyDto.setDepartmentNames(Arrays.asList("Finance", "Marketing"));
        companyDto.setMembers(Arrays.asList(103L, 104L));
        companyDto.setProjectIds( Arrays.asList(201L, 202L));

        // Then assert the values are correct
        assertThat(companyDto.getId()).isEqualTo(1L);
        assertThat(companyDto.getName()).isEqualTo("New Company");
        assertThat(companyDto.getDepartmentNames()).contains("Finance", "Marketing");
        assertThat(companyDto.getMembers()).containsExactly(103L, 104L);
        assertThat(companyDto.getProjectIds()).containsExactly(201L, 202L);
    }

}
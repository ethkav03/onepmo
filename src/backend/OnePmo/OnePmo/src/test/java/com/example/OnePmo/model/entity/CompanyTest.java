package com.example.OnePmo.model.entity;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
// TODO add ownerid

@ActiveProfiles("test")
public class CompanyTest {

    @AfterEach
    void tearDown() {
    }

    @Test
    public void testCompany_Constructor() {
        // Given a Company created with the constructor
        Company company = new Company("Test Company", 1L);

        // Then assert the values are correct
        assertThat(company.getName()).isEqualTo("Test Company");
        assertThat(company.getOwnerId()).isEqualTo(1L);
        assertThat(company.getDepartments()).isNotNull();
        assertThat(company.getProjects()).isNotNull();
        assertThat(company.getDepartments()).isEmpty();
        assertThat(company.getProjects()).isEmpty();
        assertThat(company.getMembers()).isNotNull();
        assertThat(company.getMembers()).isEmpty();
    }

    @Test
    public void testCompany_NoArgsConstructorAndSetters() {
        // Given a Company created with no args constructor
        Company company = new Company();
        Project project1 = new Project();
        Project project2 = new Project();
        List<Project> projects = new ArrayList<>(Arrays.asList(project1, project2));

        // When setting values
        company.setId(1L);
        company.setName("New Company");
        company.setOwnerId(2L);
        company.setProjects(projects);
        company.setMembers(Arrays.asList(101L, 102L));

        // Then assert the values are correct
        assertThat(company.getId()).isEqualTo(1L);
        assertThat(company.getName()).isEqualTo("New Company");
        assertThat(company.getOwnerId()).isEqualTo(2L);
        assertThat(company.getDepartments()).isEmpty();
        assertThat(company.getProjects()).containsExactly(project1, project2);
        assertThat(company.getMembers()).containsExactly(101L, 102L);
    }

    @Test
    public void testCompany_Builder() {
        // Given a Company built with the builder
        List<Long> members = Arrays.asList(101L, 102L);
        List<Department> departments = new ArrayList<>();
        User user = User.builder().id(2L).build();

        Company company = Company.builder()
                .id(1L)
                .name("Test Company")
                .ownerId(user.getId())
                .departments(departments)
                .members(members)
                .build();

        // Then assert the values are correct
        assertThat(company.getId()).isEqualTo(1L);
        assertThat(company.getName()).isEqualTo("Test Company");
        assertThat(company.getOwnerId()).isEqualTo(2L);
        assertThat(company.getDepartments()).isEqualTo(departments);
        assertThat(company.getProjects()).isEmpty();
        assertThat(company.getMembers()).isEqualTo(members);
    }
}
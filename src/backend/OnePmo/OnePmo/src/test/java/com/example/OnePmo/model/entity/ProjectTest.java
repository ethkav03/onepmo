package com.example.OnePmo.model.entity;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
public class ProjectTest {

    @AfterEach
    void tearDown() {
    }

    @Test
    public void testProject_Builder() {
        LocalDate createdDate = LocalDate.now();
        LocalDate dueDate = createdDate.plusDays(10);
        List<Long> members = Arrays.asList(1L, 2L);
        Company company = new Company();

        // Given a Project created using the builder
        Project project = Project.builder()
                .id(1L)
                .projectCode("EJ")
                .projectName("Test Project")
                .projectLead(101L)
                .projectApprover(201L)
                .description("Test Description")
                .created(createdDate)
                .createdById(301L)
                .due(dueDate)
                .members(members)
                .company(company)
                .isApproved(false)
                .build();

        // Then assert the values are correct
        assertThat(project.getId()).isEqualTo(1L);
        assertThat(project.getProjectCode()).isEqualTo("EJ");
        assertThat(project.getProjectName()).isEqualTo("Test Project");
        assertThat(project.getProjectLead()).isEqualTo(101L);
        assertThat(project.getProjectApprover()).isEqualTo(201L);
        assertThat(project.getDescription()).isEqualTo("Test Description");
        assertThat(project.getCreated()).isEqualTo(createdDate);
        assertThat(project.getCreatedById()).isEqualTo(301L);
        assertThat(project.getDue()).isEqualTo(dueDate);
        assertThat(project.getMembers()).containsExactly(1L, 2L);
        assertThat(project.getCompany()).isEqualTo(company);
        assertThat(project.getTasks()).isEmpty();
        assertThat(project.getTasks()).isEmpty();
        assertThat(project.getIsApproved()).isFalse();
    }

    @Test
    public void testProject_Constructor() {
        LocalDate createdDate = LocalDate.now();
        Company company = new Company();

        // Given a Project created using the constructor
        Project project = new Project("Test Project", "EJ", 101L,  company, 201L, createdDate, 301L);

        // Then assert the values are correct
        assertThat(project.getProjectCode()).isEqualTo("EJ");
        assertThat(project.getProjectName()).isEqualTo("Test Project");
        assertThat(project.getProjectLead()).isEqualTo(101L);
        assertThat(project.getProjectApprover()).isEqualTo(201L);
        assertThat(project.getCreated()).isEqualTo(createdDate);
        assertThat(project.getCreatedById()).isEqualTo(301L);
        assertThat(project.getCompany()).isEqualTo(company);
        assertThat(project.getTasks()).isEmpty();
        assertThat(project.getMembers()).isEmpty();
        assertThat(project.getIsApproved()).isFalse();
    }

    @Test
    public void testProject_Setters() {
        LocalDate createdDate = LocalDate.now();
        LocalDate dueDate = createdDate.plusDays(5);
        List<Long> members = Arrays.asList(101L, 102L);
        Company company = new Company();
        Task task = new Task();
        List<Task> taskList = Arrays.asList(task);

        // Given a Project created with no args constructor
        Project project = new Project();

        // When setting new values
        project.setId(1L);
        project.setProjectCode("EJ");
        project.setProjectName("Updated Project");
        project.setProjectLead(102L);
        project.setProjectApprover(202L);
        project.setDescription("Updated Description");
        project.setCreated(createdDate);
        project.setCreatedById(302L);
        project.setDue(dueDate);
        project.setMembers(members);
        project.setTasks(taskList);
        project.setCompany(company);
        project.setTasks(taskList);
        project.setIsApproved(true);

        // Then assert the new values are correct
        assertThat(project.getId()).isEqualTo(1L);
        assertThat(project.getProjectCode()).isEqualTo("EJ");
        assertThat(project.getProjectName()).isEqualTo("Updated Project");
        assertThat(project.getProjectLead()).isEqualTo(102L);
        assertThat(project.getProjectApprover()).isEqualTo(202L);
        assertThat(project.getDescription()).isEqualTo("Updated Description");
        assertThat(project.getTasks()).isEqualTo(taskList);
        assertThat(project.getCreated()).isEqualTo(createdDate);
        assertThat(project.getCreatedById()).isEqualTo(302L);
        assertThat(project.getDue()).isEqualTo(dueDate);
        assertThat(project.getMembers()).containsExactly(101L, 102L);
        assertThat(project.getCompany()).isEqualTo(company);
        assertThat(project.getIsApproved()).isTrue();
    }
}

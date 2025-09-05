package com.example.OnePmo.model.dto;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
public class ProjectDtoTest {

    @AfterEach
    void tearDown() {
    }

    @Test
    public void testProjectDto_Builder() {
        List<Long> members = Arrays.asList(1L, 2L);
        LocalDate createdDate = LocalDate.now();
        LocalDate dueDate = createdDate.plusDays(10);

        // Given a ProjectDto created using the builder
        ProjectDto projectDto = ProjectDto.builder()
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
                .companyId(401L)
                .isApproved(true)
                .build();

        // Then assert the values are correct
        assertThat(projectDto.getId()).isEqualTo(1L);
        assertThat(projectDto.getProjectCode()).isEqualTo("EJ");
        assertThat(projectDto.getProjectName()).isEqualTo("Test Project");
        assertThat(projectDto.getProjectLead()).isEqualTo(101L);
        assertThat(projectDto.getProjectApprover()).isEqualTo(201L);
        assertThat(projectDto.getDescription()).isEqualTo("Test Description");
        assertThat(projectDto.getCreated()).isEqualTo(createdDate);
        assertThat(projectDto.getCreatedById()).isEqualTo(301L);
        assertThat(projectDto.getDue()).isEqualTo(dueDate);
        assertThat(projectDto.getMembers()).containsExactly(1L, 2L);
        assertThat(projectDto.getCompanyId()).isEqualTo(401L);
        assertThat(projectDto.getIsApproved()).isTrue();
    }

    @Test
    public void testProjectDto_Constructor() {
        List<Long> members = Arrays.asList(1L, 2L);
        LocalDate createdDate = LocalDate.now();
        LocalDate dueDate = createdDate.plusDays(10);

        // Given a ProjectDto created using the constructor
        ProjectDto projectDto = new ProjectDto(1L, "EJ", "Test Project", 101L, 201L, "Test Description", createdDate, 301L, dueDate, new ArrayList<>(),  members, new ArrayList<>(), 401L, true);

        // Then assert the values are correct
        assertThat(projectDto.getId()).isEqualTo(1L);
        assertThat(projectDto.getProjectCode()).isEqualTo("EJ");
        assertThat(projectDto.getProjectName()).isEqualTo("Test Project");
        assertThat(projectDto.getProjectLead()).isEqualTo(101L);
        assertThat(projectDto.getProjectApprover()).isEqualTo(201L);
        assertThat(projectDto.getDescription()).isEqualTo("Test Description");
        assertThat(projectDto.getCreated()).isEqualTo(createdDate);
        assertThat(projectDto.getCreatedById()).isEqualTo(301L);
        assertThat(projectDto.getDue()).isEqualTo(dueDate);
        assertThat(projectDto.getMeetingTranscripts()).isEmpty();
        assertThat(projectDto.getTasks()).isEmpty();
        assertThat(projectDto.getMembers()).containsExactly(1L, 2L);
        assertThat(projectDto.getCompanyId()).isEqualTo(401L);
        assertThat(projectDto.getIsApproved()).isTrue();
    }

    @Test
    public void testProjectDto_Setters() {
        List<Long> members = Arrays.asList(1L, 2L);
        LocalDate createdDate = LocalDate.now();
        LocalDate dueDate = createdDate.plusDays(10);

        // Given a ProjectDto created with no args constructor
        ProjectDto projectDto = new ProjectDto();

        // When setting values
        projectDto.setId(1L);
        projectDto.setProjectCode("EJ");
        projectDto.setProjectName("Updated Project");
        projectDto.setProjectLead(102L);
        projectDto.setProjectApprover(202L);
        projectDto.setDescription("Updated Description");
        projectDto.setCreated(createdDate);
        projectDto.setCreatedById(302L);
        projectDto.setDue(dueDate);
        projectDto.setMembers(members);
        projectDto.setTasks(Arrays.asList(502L, 602L));
        projectDto.setCompanyId(402L);
        projectDto.setIsApproved(false);

        // Then assert the new values are correct
        assertThat(projectDto.getId()).isEqualTo(1L);
        assertThat(projectDto.getProjectCode()).isEqualTo("EJ");
        assertThat(projectDto.getProjectName()).isEqualTo("Updated Project");
        assertThat(projectDto.getProjectLead()).isEqualTo(102L);
        assertThat(projectDto.getProjectApprover()).isEqualTo(202L);
        assertThat(projectDto.getDescription()).isEqualTo("Updated Description");
        assertThat(projectDto.getCreated()).isEqualTo(createdDate);
        assertThat(projectDto.getCreatedById()).isEqualTo(302L);
        assertThat(projectDto.getDue()).isEqualTo(dueDate);
        assertThat(projectDto.getMembers()).containsExactly(1L, 2L);
        assertThat(projectDto.getCompanyId()).isEqualTo(402L);
        assertThat(projectDto.getTasks()).containsExactly(502L, 602L);
        assertThat(projectDto.getIsApproved()).isFalse();
    }
}

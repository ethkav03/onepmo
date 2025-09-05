package com.example.OnePmo.model.command;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
public class ProjectCommandTest {
    @AfterEach
    void tearDown() {
    }


    @Test
    public void testProjectCommand_Builder() {
        List<Long> members = Arrays.asList(1L, 2L, 3L);
        LocalDate dueDate = LocalDate.now();

        // Given a ProjectCommand created using the builder
        ProjectCommand projectCommand = ProjectCommand.builder()
                .projectName("Test Project")
                .projectCode("EJ")
                .projectLead(101L)
                .projectApprover(201L)
                .description("This is a test project")
                .due(dueDate)
                .members(members)
                .build();

        // Then assert the values are correct
        assertThat(projectCommand.getProjectName()).isEqualTo("Test Project");
        assertThat(projectCommand.getProjectCode()).isEqualTo("EJ");
        assertThat(projectCommand.getProjectLead()).isEqualTo(101L);
        assertThat(projectCommand.getProjectApprover()).isEqualTo(201L);
        assertThat(projectCommand.getDescription()).isEqualTo("This is a test project");
        assertThat(projectCommand.getDue()).isEqualTo(dueDate);
        assertThat(projectCommand.getMembers()).containsExactly(1L, 2L, 3L);
    }

    @Test
    public void testProjectCommand_Constructor() {
        List<Long> members = Arrays.asList(1L, 2L, 3L);
        LocalDate dueDate = LocalDate.now();

        // Given a ProjectCommand created using the constructor
        ProjectCommand projectCommand = new ProjectCommand("Test Project", "EJ", 101L, 201L, "This is a test project", dueDate, members);

        // Then assert the values are correct
        assertThat(projectCommand.getProjectName()).isEqualTo("Test Project");
        assertThat(projectCommand.getProjectCode()).isEqualTo("EJ");
        assertThat(projectCommand.getProjectLead()).isEqualTo(101L);
        assertThat(projectCommand.getProjectApprover()).isEqualTo(201L);
        assertThat(projectCommand.getDescription()).isEqualTo("This is a test project");
        assertThat(projectCommand.getDue()).isEqualTo(dueDate);
        assertThat(projectCommand.getMembers()).containsExactly(1L, 2L, 3L);
    }

    @Test
    public void testProjectCommand_Setters() {
        List<Long> members = Arrays.asList(101L, 102L);
        LocalDate dueDate = LocalDate.now();

        // Given a ProjectCommand created with the no args constructor
        ProjectCommand projectCommand = new ProjectCommand();

        // When setting values
        projectCommand.setProjectName("Updated Project");
        projectCommand.setProjectCode("EJ");
        projectCommand.setProjectLead(102L);
        projectCommand.setProjectApprover(202L);
        projectCommand.setDescription("Updated description");
        projectCommand.setDue(dueDate);
        projectCommand.setMembers(members);

        // Then assert the values are correct
        assertThat(projectCommand.getProjectName()).isEqualTo("Updated Project");
        assertThat(projectCommand.getProjectCode()).isEqualTo("EJ");
        assertThat(projectCommand.getProjectLead()).isEqualTo(102L);
        assertThat(projectCommand.getProjectApprover()).isEqualTo(202L);
        assertThat(projectCommand.getDescription()).isEqualTo("Updated description");
        assertThat(projectCommand.getDue()).isEqualTo(dueDate);
        assertThat(projectCommand.getMembers()).containsExactly(101L, 102L);
    }
}

package com.example.OnePmo.model.command;

import com.example.OnePmo.model.entity.Status;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
public class TaskCommandTest {

    @AfterEach
    void tearDown() {
    }

    @Test
    public void testTaskCommand_Constructor() {
        List<String> assignedTo = Arrays.asList("Alice", "Bob");
        LocalDate dueDate = LocalDate.now();

        // Given a TaskCommand created using constructor
        TaskCommand taskCommand = new TaskCommand("Task Header", "Task Description", dueDate, Status.REVIEW, assignedTo);

        // Then assert the values are correct
        assertThat(taskCommand.getTaskHeader()).isEqualTo("Task Header");
        assertThat(taskCommand.getTaskDescription()).isEqualTo("Task Description");
        assertThat(taskCommand.getDue()).isEqualTo(dueDate);
        assertThat(taskCommand.getStatus()).isEqualTo(Status.REVIEW);
        assertThat(taskCommand.getAssignedTo()).containsExactly("Alice", "Bob");
    }

    @Test
    public void testTaskCommand_Builder() {
        List<String> assignedTo = Arrays.asList("Alice", "Bob");
        LocalDate dueDate = LocalDate.now();

        // Given a TaskCommand created using constructor
        TaskCommand taskCommand = new TaskCommand("Task Header", "Task Description", dueDate, Status.REVIEW, assignedTo);
        TaskCommand taskCommand1 = TaskCommand.builder()
                .taskHeader("Task Header")
                .taskDescription("Task Description")
                .due(dueDate)
                .status(Status.REVIEW)
                .assignedTo(assignedTo)
                .build();

        // Then assert the values are correct
        assertThat(taskCommand.getTaskHeader()).isEqualTo("Task Header");
        assertThat(taskCommand.getTaskDescription()).isEqualTo("Task Description");
        assertThat(taskCommand.getDue()).isEqualTo(dueDate);
        assertThat(taskCommand.getStatus()).isEqualTo(Status.REVIEW);
        assertThat(taskCommand.getAssignedTo()).containsExactly("Alice", "Bob");
    }

    @Test
    public void testTaskCommand_Setters() {
        List<String> assignedTo = Arrays.asList("Alice", "Bob");
        LocalDate dueDate = LocalDate.now();

        // Given a TaskCommand created with no-args constructor
        TaskCommand taskCommand = new TaskCommand();

        // When setting new values
        taskCommand.setTaskHeader("Updated Task Header");
        taskCommand.setTaskDescription("Updated Task Description");
        taskCommand.setDue(dueDate);
        taskCommand.setStatus(Status.NEW);
        taskCommand.setAssignedTo(assignedTo);

        // Then assert the new values are correct
        assertThat(taskCommand.getTaskHeader()).isEqualTo("Updated Task Header");
        assertThat(taskCommand.getTaskDescription()).isEqualTo("Updated Task Description");
        assertThat(taskCommand.getDue()).isEqualTo(dueDate);
        assertThat(taskCommand.getStatus()).isEqualTo(Status.NEW);
        assertThat(taskCommand.getAssignedTo()).containsExactly("Alice", "Bob");
    }
}

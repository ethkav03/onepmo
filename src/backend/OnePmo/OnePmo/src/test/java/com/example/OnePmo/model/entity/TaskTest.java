package com.example.OnePmo.model.entity;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
public class TaskTest {

    @AfterEach
    void tearDown() {
    }

    @Test
    public void testTask_Constructor() {
        Project project = new Project();
        LocalDateTime createdDate = LocalDateTime.now();
        LocalDate dueDate = LocalDate.now();
        List<String> assignedTo = Arrays.asList("Alice", "Bob");

        // Given a Task created using constructor
        Task task = new Task("TASK001", "Task Description", 201L);
        task.setCreated(createdDate);
        task.setProject(project);
        task.setDue(dueDate);
        task.setStatus(Status.NEW);
        task.setTaskHeader("Task Header");
        task.setAssignedTo(assignedTo);

        // Then assert the values are correct
        assertThat(task.getProject()).isEqualTo(project);
        assertThat(task.getCustomTaskId()).isEqualTo("TASK001");
        assertThat(task.getTaskDescription()).isEqualTo("Task Description");
        assertThat(task.getCreatedById()).isEqualTo(201L);
        assertThat(task.getCreated()).isEqualTo(createdDate);
        assertThat(task.getProject()).isEqualTo(project);
        assertThat(task.getDue()).isEqualTo(dueDate);
        assertThat(task.getStatus()).isEqualTo(Status.NEW);
        assertThat(task.getTaskHeader()).isEqualTo("Task Header");
        assertThat(task.getAssignedTo()).containsExactly("Alice", "Bob");
    }

    @Test
    public void testTask_Builder() {
        Project project = new Project();
        LocalDateTime createdDate = LocalDateTime.now();
        LocalDate dueDate = LocalDate.now();
        List<String> assignedTo = Arrays.asList("Alice", "Bob");

        // Given a Task created using the builder
        Task task = Task.builder()
                .id(1L)
                .project(project)
                .customTaskId("TASK002")
                .taskDescription("Updated Task Description")
                .createdById(202L)
                .created(createdDate)
                .due(dueDate)
                .status(Status.REVIEW)
                .taskHeader("Updated Task Header")
                .assignedTo(assignedTo)
                .build();

        // Then assert the values are correct
        assertThat(task.getId()).isEqualTo(1L);
        assertThat(task.getProject()).isEqualTo(project);
        assertThat(task.getCustomTaskId()).isEqualTo("TASK002");
        assertThat(task.getTaskDescription()).isEqualTo("Updated Task Description");
        assertThat(task.getCreatedById()).isEqualTo(202L);
        assertThat(task.getCreated()).isEqualTo(createdDate);
        assertThat(task.getDue()).isEqualTo(dueDate);
        assertThat(task.getStatus()).isEqualTo(Status.REVIEW);
        assertThat(task.getTaskHeader()).isEqualTo("Updated Task Header");
        assertThat(task.getAssignedTo()).containsExactly("Alice", "Bob");
    }

    @Test
    public void testTask_Setters() {
        Project project = new Project();
        LocalDateTime createdDate = LocalDateTime.now();
        LocalDate dueDate = LocalDate.now();
        List<String> assignedTo = Arrays.asList("Alice", "Bob");

        // Given a Task created using the no args constructor
        Task task = new Task();

        // When the new values are set
        task.setProject(project);
        task.setCustomTaskId("EJ002");
        task.setTaskDescription("Updated Task Description");
        task.setCreatedById(201L);
        task.setCreated(createdDate);
        task.setDue(dueDate);
        task.setStatus(Status.REVIEW);
        task.setTaskHeader("Updated Task Header");
        task.setAssignedTo(assignedTo);

        // Then assert the new values are correct
        assertThat(task.getProject()).isEqualTo(project);
        assertThat(task.getCustomTaskId()).isEqualTo("EJ002");
        assertThat(task.getTaskDescription()).isEqualTo("Updated Task Description");
        assertThat(task.getCreatedById()).isEqualTo(201L);
        assertThat(task.getCreated()).isEqualTo(createdDate);
        assertThat(task.getDue()).isEqualTo(dueDate);
        assertThat(task.getStatus()).isEqualTo(Status.REVIEW);
        assertThat(task.getTaskHeader()).isEqualTo("Updated Task Header");
        assertThat(task.getAssignedTo()).containsExactly("Alice", "Bob");
    }

}

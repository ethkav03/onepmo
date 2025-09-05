package com.example.OnePmo.model.dto;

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
public class TaskDtoTest {

    @AfterEach
    void tearDown() {
    }

    @Test
    public void testTaskDto_Builder() {
        List<String> assignedTo = Arrays.asList("Alice", "Bob");
        List<Long> commentIds = Arrays.asList(3L, 4L);
        LocalDateTime createdDate = LocalDateTime.now();
        LocalDate dueDate = LocalDate.now();

        // Given a TaskDto created using the builder
        TaskDto taskDto = TaskDto.builder()
                .id(1L)
                .customTaskId("EJ001")
                .projectId(101L)
                .taskDescription("Test task description")
                .createdById(201L)
                .created(createdDate)
                .due(dueDate)
                .status(Status.REVIEW)
                .taskHeader("Task Header")
                .assignedTo(assignedTo)
                .commentIds(commentIds)
                .build();

        // Then assert the values are correct
        assertThat(taskDto.getId()).isEqualTo(1L);
        assertThat(taskDto.getCustomTaskId()).isEqualTo("EJ001");
        assertThat(taskDto.getProjectId()).isEqualTo(101L);
        assertThat(taskDto.getTaskDescription()).isEqualTo("Test task description");
        assertThat(taskDto.getCreatedById()).isEqualTo(201L);
        assertThat(taskDto.getCreated()).isEqualTo(createdDate);
        assertThat(taskDto.getDue()).isEqualTo(dueDate);
        assertThat(taskDto.getStatus()).isEqualTo(Status.REVIEW);
        assertThat(taskDto.getTaskHeader()).isEqualTo("Task Header");
        assertThat(taskDto.getAssignedTo()).containsExactly("Alice", "Bob");
        assertThat(taskDto.getCommentIds()).containsExactly(3L, 4L);
    }

    @Test
    public void testTaskDto_Constructor() {
        List<String> assignedTo = Arrays.asList("Alice", "Bob");
        List<Long> commentIds = Arrays.asList(3L, 4L);
        LocalDateTime createdDate = LocalDateTime.now();
        LocalDate dueDate = LocalDate.now();

        // Given a TaskDto created using the builder
        TaskDto taskDto = new TaskDto(1L, "EJ001", 101L, "Test task description", 201L, createdDate, dueDate, Status.REVIEW, "Task Header", assignedTo, commentIds);

        // Then assert the values are correct
        assertThat(taskDto.getId()).isEqualTo(1L);
        assertThat(taskDto.getCustomTaskId()).isEqualTo("EJ001");
        assertThat(taskDto.getProjectId()).isEqualTo(101L);
        assertThat(taskDto.getTaskDescription()).isEqualTo("Test task description");
        assertThat(taskDto.getCreatedById()).isEqualTo(201L);
        assertThat(taskDto.getCreated()).isEqualTo(createdDate);
        assertThat(taskDto.getDue()).isEqualTo(dueDate);
        assertThat(taskDto.getStatus()).isEqualTo(Status.REVIEW);
        assertThat(taskDto.getTaskHeader()).isEqualTo("Task Header");
        assertThat(taskDto.getAssignedTo()).containsExactly("Alice", "Bob");
        assertThat(taskDto.getCommentIds()).containsExactly(3L, 4L);
    }

    @Test
    public void testTaskDto_Setters() {
        List<String> assignedTo = Arrays.asList("Alice", "Bob");
        List<Long> commentIds = Arrays.asList(3L, 4L);
        LocalDateTime createdDate = LocalDateTime.now();
        LocalDate dueDate = LocalDate.now();

        // Given a TaskDto created with no args constructor
        TaskDto taskDto = new TaskDto();

        // When setting new values
        taskDto.setId(1L);
        taskDto.setCustomTaskId("EJ002");
        taskDto.setProjectId(102L);
        taskDto.setTaskDescription("Updated task description");
        taskDto.setCreatedById(202L);
        taskDto.setCreated(createdDate);
        taskDto.setDue(dueDate);
        taskDto.setStatus(Status.REVIEW);
        taskDto.setTaskHeader("Updated Task Header");
        taskDto.setAssignedTo(assignedTo);
        taskDto.setCommentIds(commentIds);

        // Then assert the new values are correct
        assertThat(taskDto.getId()).isEqualTo(1L);
        assertThat(taskDto.getCustomTaskId()).isEqualTo("EJ002");
        assertThat(taskDto.getProjectId()).isEqualTo(102L);
        assertThat(taskDto.getTaskDescription()).isEqualTo("Updated task description");
        assertThat(taskDto.getCreatedById()).isEqualTo(202L);
        assertThat(taskDto.getCreated()).isEqualTo(createdDate);
        assertThat(taskDto.getDue()).isEqualTo(dueDate);
        assertThat(taskDto.getStatus()).isEqualTo(Status.REVIEW);
        assertThat(taskDto.getTaskHeader()).isEqualTo("Updated Task Header");
        assertThat(taskDto.getAssignedTo()).containsExactly("Alice", "Bob");
        assertThat(taskDto.getCommentIds()).containsExactly(3L, 4L);
    }
}

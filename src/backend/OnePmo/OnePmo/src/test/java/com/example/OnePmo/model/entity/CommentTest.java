package com.example.OnePmo.model.entity;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

// TODO create tests to test json in content
@ActiveProfiles("test")
public class CommentTest {

    @AfterEach
    void tearDown() {
    }

    @Test
    public void testComment_Builder() {
        LocalDateTime now = LocalDateTime.now();
        Task task = new Task();

        // Given a Comment built using the builder
        Comment comment = Comment.builder()
                .userId(1L)
                .content("Test text")
                .created(now)
                .task(task)
                .build();

        // Then assert the values are correct
        assertThat(comment.getUserId()).isEqualTo(1L);
        assertThat(comment.getContent()).isEqualTo("Test text");
        assertThat(comment.getCreated()).isEqualTo(now);
        assertThat(comment.getTask()).isEqualTo(task);

        // Then Check the values aren't just passing
        assertThat(comment.getUserId()).isNotEqualTo(2L);
        assertThat(comment.getContent()).isNotEqualTo("Test different text");
    }

    @Test
    public void testComment_AllArgsConstructor() {
        LocalDateTime now = LocalDateTime.now();
        Task task = new Task();

        // Given a Comment created with the constructor
        Comment comment = new Comment(1L, "Test text", task, now);

        // Then assert the values are correct
        assertThat(comment.getUserId()).isEqualTo(1L);
        assertThat(comment.getContent()).isEqualTo("Test text");
        assertThat(comment.getCreated()).isEqualTo(now);
        assertThat(comment.getTask()).isEqualTo(task);
    }

    @Test
    public void testComment_NoArgsConstructorAndSetters() {
        LocalDateTime now = LocalDateTime.now();
        Task task = new Task();

        // Given a Comment created with default constructor
        Comment comment = new Comment();

        // When setting values
        comment.setUserId(1L);
        comment.setContent("New text");
        comment.setCreated(now);
        comment.setTask(task);

        // Then assert the values are updated correctly
        assertThat(comment.getUserId()).isEqualTo(1L);
        assertThat(comment.getContent()).isEqualTo("New text");
        assertThat(comment.getCreated()).isEqualTo(now);
        assertThat(comment.getTask()).isEqualTo(task);
    }
}

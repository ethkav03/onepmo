package com.example.OnePmo.model.dto;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
public class CommentDtoTest {

    @AfterEach
    void tearDown() {
    }

    @Test
    public void testCommentDto_Builder() {
        LocalDateTime now = LocalDateTime.now();

        // Given a CommentDto created with the builder
        CommentDto commentDto = CommentDto.builder()
                .id(1L)
                .userId(2L)
                .created(now)
                .content("Test text")
                .taskId(3L)
                .build();

        // Then assert the values are correct
        assertThat(commentDto.getId()).isEqualTo(1L);
        assertThat(commentDto.getUserId()).isEqualTo(2L);
        assertThat(commentDto.getCreated()).isEqualTo(now);
        assertThat(commentDto.getContent()).isEqualTo("Test text");
        assertThat(commentDto.getTaskId()).isEqualTo(3L);
    }

    @Test
    public void testCommentDto_AllArgsConstructor() {
        // Given a CommentDto created with the all args constructor
        LocalDateTime now = LocalDateTime.now();
        CommentDto commentDto = new CommentDto(1L, 2L, now, "Test text", 3L);

        // Then assert the values are correct
        assertThat(commentDto.getId()).isEqualTo(1L);
        assertThat(commentDto.getUserId()).isEqualTo(2L);
        assertThat(commentDto.getCreated()).isEqualTo(now);
        assertThat(commentDto.getContent()).isEqualTo("Test text");
        assertThat(commentDto.getTaskId()).isEqualTo(3L);
    }

    @Test
    public void testCommentDto_NoArgsConstructorAndSetters() {
        LocalDateTime now = LocalDateTime.now();

        // Given a CommentDto created with the no args constructor
        CommentDto commentDto = new CommentDto();

        // When setting new values
        commentDto.setId(1L);
        commentDto.setUserId(2L);
        commentDto.setCreated(now);
        commentDto.setContent("Updated text");
        commentDto.setTaskId(3L);

        // Then assert the new values are correct
        assertThat(commentDto.getId()).isEqualTo(1L);
        assertThat(commentDto.getUserId()).isEqualTo(2L);
        assertThat(commentDto.getCreated()).isEqualTo(now);
        assertThat(commentDto.getContent()).isEqualTo("Updated text");
        assertThat(commentDto.getTaskId()).isEqualTo(3L);
    }

}




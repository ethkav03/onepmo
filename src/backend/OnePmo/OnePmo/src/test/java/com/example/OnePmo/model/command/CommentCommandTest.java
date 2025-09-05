package com.example.OnePmo.model.command;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
public class CommentCommandTest {
    @AfterEach
    void tearDown() {
    }

    @Test
    public void testCommentCommand_Builder() {
        // Given a CommentCommand built by the builder
        CommentCommand commentCommand = CommentCommand.builder()
                .content("Test content")
                .build();

        // Then assert the values are correct
        assertThat(commentCommand.getContent()).isEqualTo("Test content");
    }

    @Test
    public void testCommentCommand_AllArgsConstructor() {
        // Given a CommentCommand created using the constructor
        CommentCommand commentCommand = new CommentCommand("Test content");

        // Then assert the values are correct
        assertThat(commentCommand.getContent()).isEqualTo("Test content");
    }

    @Test
    public void testCommentCommand_NoArgsConstructorAndSetters() {
        // Given a CommentCommand created with no-args constructor
        CommentCommand commentCommand = new CommentCommand();

        // When setting values
        commentCommand.setContent("Updated content");

        // Then assert the values are correct
        assertThat(commentCommand.getContent()).isEqualTo("Updated content");
    }
}

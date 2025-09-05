package com.example.OnePmo.service;

import com.example.OnePmo.dao.CommentRepository;
import com.example.OnePmo.dao.TaskRepository;
import com.example.OnePmo.mapper.CustomModelMapper;
import com.example.OnePmo.model.command.CommentCommand;
import com.example.OnePmo.model.dto.CommentDto;
import com.example.OnePmo.model.entity.Comment;
import com.example.OnePmo.dataLoaders.TestDataLoader;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class CommentServiceTest {

    @MockBean
    private CommentRepository commentRepository;

    @MockBean
    private TaskRepository taskRepository;

    @Autowired
    private CustomModelMapper mapper;

    @Autowired
    private TestDataLoader dataLoader;

    @Autowired
    private CommentService commentService;

    @BeforeEach
    void setUp() {
        dataLoader.loadTasks();
        dataLoader.loadComments();
        dataLoader.loadCommentCommands();
    }

    @AfterEach
    void tearDown() {
    }

    @Test
    void testCreateComment() {
        Long taskId = dataLoader.taskA1.getId();
        CommentCommand commentCommand = dataLoader.commentCommand1;
        Comment comment = new Comment(1L, commentCommand.getContent(), dataLoader.taskA1, LocalDateTime.now());

        given(taskRepository.findById(taskId)).willReturn(Optional.of(dataLoader.taskA1));
        given(commentRepository.save(any(Comment.class))).willReturn(comment);

        commentService.createComment(taskId, 1L, commentCommand);

        verify(taskRepository, times(1)).findById(taskId);
        verify(commentRepository, times(1)).save(any(Comment.class));
    }

    @Test
    void testCreateComment_TaskNotFound() {
        Long invalidTaskId = 999L;
        CommentCommand commentCommand = dataLoader.commentCommand1;

        given(taskRepository.findById(invalidTaskId)).willReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> commentService.createComment(invalidTaskId, 1L, commentCommand));
    }

    @Test
    void testGetComment() {
        Long commentId = dataLoader.commentA1.getId();
        given(commentRepository.findById(commentId)).willReturn(Optional.of(dataLoader.commentA1));

        CommentDto result = commentService.getComment(commentId);

        assertThat(result).isNotNull();
        verify(commentRepository, times(1)).findById(commentId);
    }

    @Test
    void testGetComment_NotFound() {
        Long invalidCommentId = 999L;
        given(commentRepository.findById(invalidCommentId)).willReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> commentService.getComment(invalidCommentId));
    }

    @Test
    void testGetAllCommentsByTask() {
        Long taskId = dataLoader.taskA1.getId();
        given(commentRepository.findByTaskId(taskId)).willReturn(Optional.of(Arrays.asList(dataLoader.commentA1)));

        List<CommentDto> result = commentService.getAllCommentsByTask(taskId);

        assertThat(result).hasSize(1).contains(mapper.toCommentDto(dataLoader.commentA1));
        verify(commentRepository, times(1)).findByTaskId(taskId);
    }

    @Test
    void testUpdateComment() {
        Long commentId = dataLoader.commentA1.getId();
        Long requestId = dataLoader.user1.getId();
        CommentCommand updateCommand = dataLoader.commentCommand2;

        given(commentRepository.findById(commentId)).willReturn(Optional.of(dataLoader.commentA1));
        given(commentRepository.save(dataLoader.commentA1)).willReturn(dataLoader.commentA1);

        Comment result = commentService.updateComment(commentId, updateCommand, requestId);

        assertThat(result).isNotNull();
        assertThat(result.getContent()).isEqualTo(updateCommand.getContent());
        verify(commentRepository, times(1)).findById(commentId);
        verify(commentRepository, times(1)).save(dataLoader.commentA1);
    }
    @Test
    void testUpdateComment_NotOwner() {
        Long commentId = dataLoader.commentA1.getId();
        Long requestId = dataLoader.user2.getId();
        CommentCommand updateCommand = dataLoader.commentCommand2;

        given(commentRepository.findById(commentId)).willReturn(Optional.of(dataLoader.commentA1));

        AccessDeniedException exception = assertThrows(AccessDeniedException.class,
                () -> commentService.updateComment(commentId, updateCommand, requestId));
        assertEquals("You are not authorised to update this comment.", exception.getMessage());

        verify(commentRepository, times(1)).findById(commentId);

    }

    @Test
    void testUpdateComment_NotFound() {
        Long invalidCommentId = 999L;
        Long requestId = dataLoader.user1.getId();
        CommentCommand updateCommand = dataLoader.commentCommand2;

        given(commentRepository.findById(invalidCommentId)).willReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> commentService.updateComment(invalidCommentId, updateCommand, requestId));
    }

    @Test
    void testDeleteComment() {
        Long commentId = dataLoader.commentA1.getId();
        Long requestId = dataLoader.user1.getId();

        given(commentRepository.findById(commentId)).willReturn(Optional.of(dataLoader.commentA1));

        commentService.deleteComment(commentId, requestId);

        verify(commentRepository, times(1)).findById(commentId);
        verify(commentRepository, times(1)).deleteById(commentId);
    }

    @Test
    void testDeleteComment_NotOwner() {
        Long commentId = dataLoader.commentA1.getId();
        Long requestId = dataLoader.user2.getId();

        given(commentRepository.findById(commentId)).willReturn(Optional.of(dataLoader.commentA1));

        AccessDeniedException exception = assertThrows(AccessDeniedException.class,
                () -> commentService.deleteComment(commentId, requestId));
        assertEquals("You are not authorised to delete this comment.", exception.getMessage());

        verify(commentRepository, times(1)).findById(commentId);
    }

    @Test
    void testDeleteComment_NotFound() {
        Long invalidCommentId = 999L;
        Long requestId = dataLoader.user1.getId();
        given(commentRepository.findByTaskId(invalidCommentId)).willReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> commentService.deleteComment(invalidCommentId, requestId));
    }
}


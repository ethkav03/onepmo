package com.example.OnePmo.controller;

import com.example.OnePmo.dao.UserRepository;
import com.example.OnePmo.model.command.CommentCommand;
import com.example.OnePmo.model.dto.CommentDto;
import com.example.OnePmo.model.entity.Comment;
import com.example.OnePmo.service.CommentService;
import com.example.OnePmo.service.CustomOAuth2UserService;
import com.example.OnePmo.dataLoaders.TestDataLoader;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class CommentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CommentService commentService;

    @MockBean
    private CustomOAuth2UserService customOAuth2UserService;

    @MockBean
    private UserRepository userRepository;

    @Autowired
    private TestDataLoader dataLoader;

    @BeforeEach
    void setUp() {
        dataLoader.loadComments();
        dataLoader.loadCommentCommands();
        dataLoader.loadUsers();
    }

    @AfterEach
    void tearDown() {
        dataLoader.clearUsers();
    }

    @Test
    @WithMockUser("testUser")
    void testGetAllCommentsByTask() throws Exception {
        Long taskId = dataLoader.taskA1.getId();
        List<CommentDto> comments = List.of(
                dataLoader.commentDtoA1,
                dataLoader.commentDtoA2
        );

        when(commentService.getAllCommentsByTask(taskId)).thenReturn(comments);

        mockMvc.perform(get("/tasks/{taskId}/comments", taskId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(comments.size()));

        verify(commentService, Mockito.times(1)).getAllCommentsByTask(taskId);
    }
    @Test
    void testGetAllCommentsByTask_UnAuthorised() throws Exception {
        Long taskId = dataLoader.taskA1.getId();

        // Expect a 302 response to redirect to google login
        mockMvc.perform(get("/tasks/{taskId}/comments", taskId))
                .andDo(print())
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", "http://localhost/oauth2/authorization/google"));
    }

    @Test
    @WithMockUser("testUser")
    void testGetComment() throws Exception {
        Long commentId = dataLoader.commentA1.getId();
        CommentDto comment = dataLoader.commentDtoA1;

        when(commentService.getComment(commentId)).thenReturn(comment);

        mockMvc.perform(get("/tasks/{taskId}/comments/{id}", dataLoader.taskA1.getId(), commentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").value(comment.getContent()));

        verify(commentService, Mockito.times(1)).getComment(commentId);
    }
    @Test
    void testGetComment_UnAuthorised() throws Exception {
        Long commentId = dataLoader.commentA1.getId();

        mockMvc.perform(get("/tasks/{taskId}/comments/{id}", dataLoader.taskA1.getId(), commentId))
                .andDo(print())
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", "http://localhost/oauth2/authorization/google"));
    }

    @Test
    @WithMockUser("testUser")
    void testCreateComment() throws Exception {
        Long taskId = dataLoader.taskA1.getId();
        String email = dataLoader.user1.getEmail();
        Long ownerId = dataLoader.user1.getId();
        CommentCommand commentCommand = new CommentCommand("New Comment");

        Mockito.when(userRepository.findByEmail(email)).thenReturn(Optional.of(dataLoader.user1));
        Mockito.when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(ownerId);
        doNothing().when(commentService).createComment(taskId, ownerId, commentCommand);

        mockMvc.perform(post("/tasks/{taskId}/comments", taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"" + commentCommand.getContent() + "\"}"))
                .andExpect(status().isOk());

        verify(customOAuth2UserService, Mockito.times(1)).getAuthenticatedUserId(any(Authentication.class));
        verify(commentService, Mockito.times(1)).createComment(taskId, ownerId, commentCommand);
    }
    @Test
    void testCreateComment_UnAuthorised() throws Exception {
        Long taskId = dataLoader.taskA1.getId();
        CommentCommand commentCommand = new CommentCommand("New Comment");

        mockMvc.perform(post("/tasks/{taskId}/comments", taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"" + commentCommand.getContent() + "\"}"))
                .andDo(print())
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", "http://localhost/oauth2/authorization/google"));
    }

    @Test
    @WithMockUser("testUser")
    void testUpdateComment() throws Exception {
        Long commentId = dataLoader.commentA1.getId();
        Long requestId = dataLoader.user1.getId();
        CommentCommand commentCommand = new CommentCommand("Updated Comment");

        Comment updatedComment = new Comment();
        updatedComment.setContent("Updated Comment");

        when(commentService.updateComment(commentId, commentCommand, requestId)).thenReturn(updatedComment);
        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class))).thenReturn(requestId);


        mockMvc.perform(put("/tasks/{taskId}/comments/{id}", dataLoader.taskA1.getId(), commentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"" + commentCommand.getContent() + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").value("Updated Comment"));

        verify(customOAuth2UserService, times(1)).getAuthenticatedUserId(any(Authentication.class));
        verify(commentService, Mockito.times(1)).updateComment(commentId, commentCommand, requestId);
    }
    @Test
    void testUpdateComment_UnAuthorised() throws Exception {
        Long commentId = dataLoader.commentA1.getId();
        CommentCommand commentCommand = new CommentCommand("Updated Comment");


        mockMvc.perform(put("/tasks/{taskId}/comments/{id}", dataLoader.taskA1.getId(), commentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"" + commentCommand.getContent() + "\"}"))
                .andDo(print())
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", "http://localhost/oauth2/authorization/google"));
    }

    @Test
    @WithMockUser("testUser")
    void testDeleteComment() throws Exception {
        Long commentId = dataLoader.commentA1.getId();
        Long requestId = dataLoader.user1.getId();

        Mockito.when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class))).thenReturn(requestId);
        doNothing().when(commentService).deleteComment(commentId, requestId);

        mockMvc.perform(delete("/tasks/{taskId}/comments/{id}", dataLoader.taskA1.getId(), commentId))
                .andExpect(status().isOk());

        verify(customOAuth2UserService, Mockito.times(1)).getAuthenticatedUserId(any(Authentication.class));
        verify(commentService, Mockito.times(1)).deleteComment(commentId, requestId);
    }
    @Test
    void testDeleteComment_UnAuthorised() throws Exception {
        Long commentId = dataLoader.commentA1.getId();

        mockMvc.perform(delete("/tasks/{taskId}/comments/{id}", dataLoader.taskA1.getId(), commentId))
                .andDo(print())
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", "http://localhost/oauth2/authorization/google"));
    }
}

package com.example.OnePmo.integration;

import com.example.OnePmo.model.entity.Comment;
import com.example.OnePmo.model.entity.Project;
import com.example.OnePmo.model.entity.Task;
import com.example.OnePmo.service.CustomOAuth2UserService;
import com.example.OnePmo.dataLoaders.TestDataLoader;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("postgresTest")
public class CommentIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private TestDataLoader dataLoader;

    @MockBean
    private CustomOAuth2UserService customOAuth2UserService;

    @BeforeEach
    void setup() {
        dataLoader.clearTasks();
        dataLoader.clearProjects();
        dataLoader.clearCompanies();
        dataLoader.clearUsers();
        dataLoader.clearComments();

        dataLoader.loadCompanies();
        dataLoader.loadProjects();
        dataLoader.loadUsers();
        dataLoader.loadTasks();
        dataLoader.loadComments();
        dataLoader.loadCommentCommands();
    }

    @Test
    @WithMockUser
    @Transactional
    void testGetAllCommentsByTask() throws Exception {
        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        Project project = dataLoader.projectA1;
        project.setCompany(dataLoader.company1);
        project = dataLoader.saveProject(project);
        Task task = dataLoader.taskA1;
        task.setProject(project);
        task = dataLoader.saveTask(task);
        Comment comment1 = dataLoader.commentA1;
        Comment comment2 = dataLoader.commentA1;
        comment1.setTask(task);
        comment2.setTask(task);
        comment1 = dataLoader.saveComment(comment1);
        comment2 = dataLoader.saveComment(comment2);

        mockMvc.perform(get("/tasks/" + task.getId() + "/comments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].content").value(comment1.getContent()))
                .andExpect(jsonPath("$[1].content").value(comment2.getContent()));
    }

    @Test
    @WithMockUser
    @Transactional
    void testGetCommentById() throws Exception {
        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        Project project = dataLoader.projectA1;
        project.setCompany(dataLoader.company1);
        project = dataLoader.saveProject(project);
        Task task = dataLoader.taskA1;
        task.setProject(project);
        task = dataLoader.saveTask(task);
        Comment comment = dataLoader.commentA1;
        comment.setTask(task);
        comment = dataLoader.saveComment(comment);

        mockMvc.perform(get("/tasks/" + task.getId() + "/comments/" + comment.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(comment.getId()));
    }
    @Test
    @WithMockUser
    @Transactional
    void testCreateComment() throws Exception {
        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        Project project = dataLoader.projectA1;
        project.setCompany(dataLoader.company1);
        project.setMembers(List.of(dataLoader.user1.getId()));
        project = dataLoader.saveProject(project);
        Task task = dataLoader.taskA1;
        task.setProject(project);
        task = dataLoader.saveTask(task);

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(dataLoader.user1.getId());

        mockMvc.perform(post("/tasks/" + task.getId() + "/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dataLoader.commentCommand1)))
                .andExpect(status().isOk());
    }


    @Test
    @WithMockUser
    @Transactional
    void testUpdateComment() throws Exception {
        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        Project project = dataLoader.projectA1;
        project.setCompany(dataLoader.company1);
        project = dataLoader.saveProject(project);
        Task task = dataLoader.taskA1;
        task.setProject(project);
        task = dataLoader.saveTask(task);
        Comment comment = dataLoader.commentA1;
        comment.setTask(task);
        comment.setUserId(dataLoader.user1.getId());
        comment = dataLoader.saveComment(comment);


        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(dataLoader.user1.getId());

        mockMvc.perform(put("/tasks/" + task.getId() + "/comments/" + comment.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dataLoader.commentCommand2)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").value("Updated Comment"));
    }

    @Test
    @WithMockUser
    @Transactional
    void testDeleteComment() throws Exception {
        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        Project project = dataLoader.projectA1;
        project.setCompany(dataLoader.company1);
        project = dataLoader.saveProject(project);
        Task task = dataLoader.taskA1;
        task.setProject(project);
        task = dataLoader.saveTask(task);
        Comment comment = dataLoader.commentA1;
        comment.setTask(task);
        comment.setUserId(dataLoader.user1.getId());
        comment = dataLoader.saveComment(comment);

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(dataLoader.user1.getId());

        mockMvc.perform(delete("/tasks/" + task.getId() + "/comments/" + comment.getId()))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    @Transactional
    void testUpdateComment_NotTheCommentOwner() throws Exception {
        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        Project project = dataLoader.projectA1;
        project.setCompany(dataLoader.company1);
        project = dataLoader.saveProject(project);
        Task task = dataLoader.taskA1;
        task.setProject(project);
        task = dataLoader.saveTask(task);
        Comment comment = dataLoader.commentA1;
        comment.setTask(task);
        comment.setUserId(dataLoader.user1.getId());
        comment = dataLoader.saveComment(comment);

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(dataLoader.user2.getId());

        mockMvc.perform(put("/tasks/" + task.getId() + "/comments/" + comment.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dataLoader.commentCommand2)))
                .andExpect(status().isForbidden());
    }
}

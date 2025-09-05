package com.example.OnePmo.integration;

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
public class TaskIntegrationTest {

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
        dataLoader.loadCompanies();
        dataLoader.loadProjects();
        dataLoader.loadUsers();
        dataLoader.loadTasks();
    }

    @Test
    @WithMockUser
    @Transactional
    void testCreateTask() throws Exception {
        dataLoader.loadTaskCommands();
        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        Project project = dataLoader.projectA1;
        project.setCompany(dataLoader.company1);
        project.setMembers(List.of(dataLoader.user1.getId()));
        project = dataLoader.saveProject(project);

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(dataLoader.user1.getId());

        mockMvc.perform(post("/projects/" + project.getId() + "/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dataLoader.taskCommand1)))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    @Transactional
    void testGetTaskById() throws Exception {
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

        mockMvc.perform(get("/projects/" + project.getId() +"/tasks/" + task.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(task.getId()));
    }

    @Test
    @WithMockUser
    @Transactional
    void testGetAllTasks() throws Exception {
        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        Project project = dataLoader.projectA1;
        project.setCompany(dataLoader.company1);
        project.setMembers(List.of(dataLoader.user1.getId()));
        project = dataLoader.saveProject(project);
        Task task1 = dataLoader.taskA1;
        Task task2 = dataLoader.taskA2;
        task1.setProject(project);
        task2.setProject(project);
        dataLoader.saveTask(task1);
        dataLoader.saveTask(task2);

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(dataLoader.user1.getId());

        mockMvc.perform(get("/projects/" + project.getId() + "/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @WithMockUser
    @Transactional
    void testUpdateTask() throws Exception {
        dataLoader.loadTaskCommands();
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

        mockMvc.perform(put("/projects/" + project.getId() + "/tasks/" + task.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dataLoader.taskCommand1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.taskHeader").value("New Task 1"))
                .andExpect(jsonPath("$.taskDescription").value("Updated description"));
    }

    @Test
    @WithMockUser
    @Transactional
    void testDeleteTask_shouldSucceed() throws Exception {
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

        mockMvc.perform(delete("/projects/" + project.getId() + "/tasks/" + task.getId()))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    @Transactional
    void testGetTask_DoesNotExist() throws Exception {
        mockMvc.perform(get("/projects/1/tasks/9999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    @Transactional
    void testCreateTask_NotProjectMember() throws Exception {
        dataLoader.loadTaskCommands();
        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        dataLoader.projectA1.setCompany(dataLoader.company1);
        dataLoader.projectA2.setCompany(dataLoader.company1);
        dataLoader.saveProjects();

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(dataLoader.user1.getId());

        mockMvc.perform(post("/projects/" + dataLoader.projectA1.getId() + "/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dataLoader.taskCommand1)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser
    @Transactional
    void testCreateTask_ProjectDoesNotExist() throws Exception {
        dataLoader.loadTaskCommands();
        dataLoader.saveUsers();

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(dataLoader.user1.getId());

        mockMvc.perform(post("/projects/9999/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dataLoader.taskCommand1)))
                .andExpect(status().isNotFound());
    }
}


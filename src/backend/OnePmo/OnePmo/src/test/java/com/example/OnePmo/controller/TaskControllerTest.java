package com.example.OnePmo.controller;

import com.example.OnePmo.dao.UserRepository;
import com.example.OnePmo.mapper.CustomModelMapper;
import com.example.OnePmo.model.command.TaskCommand;
import com.example.OnePmo.model.dto.TaskDto;
import com.example.OnePmo.model.entity.Task;
import com.example.OnePmo.service.CustomOAuth2UserService;
import com.example.OnePmo.service.TaskService;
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

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TaskService taskService;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private CustomOAuth2UserService customOAuth2UserService;

    @Autowired
    private TestDataLoader dataLoader;

    @Autowired
    private CustomModelMapper customModelMapper;

    @BeforeEach
    void setUp() {
        dataLoader.loadTasks();
        dataLoader.loadTaskCommands();
        dataLoader.loadUsers();
    }

    @AfterEach
    void tearDown() {
    }

    @Test
    @WithMockUser("testUser")
    void testGetAllTasks() throws Exception {
        Long ownerId = dataLoader.user1.getId();

        when(customOAuth2UserService.getAuthenticatedUserId(Mockito.any(Authentication.class))).thenReturn(ownerId);

        given(taskService.getAllTasks(dataLoader.projectA1.getId(), ownerId)).willReturn(List.of());


        mockMvc.perform(get("/projects/{projectId}/tasks", dataLoader.projectA1.getId()))
                .andExpect(status().isOk());


        verify(taskService, times(1)).getAllTasks(dataLoader.projectA1.getId(), ownerId);
    }

    @Test
    void testGetAllTasks_UnAuthorised() throws Exception {
        mockMvc.perform(get("/projects/{projectId}/tasks", dataLoader.projectA1.getId()))
                .andDo(print())
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", "http://localhost/oauth2/authorization/google"));
    }

    @Test
    @WithMockUser("testUser")
    void testGetTask() throws Exception {
        Long ownerId = dataLoader.user1.getId();
        Long projectId = dataLoader.projectA1.getId();

        when(customOAuth2UserService.getAuthenticatedUserId(Mockito.any(Authentication.class))).thenReturn(ownerId);
        given(taskService.getTask(dataLoader.taskA1.getId(), projectId, ownerId)).willReturn(new TaskDto());

        mockMvc.perform(get("/projects/{projectId}/tasks/{id}", dataLoader.projectA1.getId(), dataLoader.taskA1.getId()))
                .andExpect(status().isOk());

        verify(taskService, times(1)).getTask(dataLoader.taskA1.getId(), projectId, ownerId);
    }

    @Test
    void testGetTask_UnAuthorised() throws Exception {
        mockMvc.perform(get("/projects/{projectId}/tasks/{id}", dataLoader.projectA1.getId(), dataLoader.taskA1.getId()))
                .andDo(print())
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", "http://localhost/oauth2/authorization/google"));
    }

    @Test
    @WithMockUser("testUser")
    void testCreateTask() throws Exception {
        TaskCommand taskCommand = dataLoader.taskCommand1;
        String email = dataLoader.user1.getEmail();
        Long ownerId = dataLoader.user1.getId();

        // Mock repository and service
        when(customOAuth2UserService.getAuthenticatedUserId(Mockito.any(Authentication.class))).thenReturn(ownerId);
        doNothing().when(taskService).createTask(taskCommand, dataLoader.projectA1.getId(), 1L);

        mockMvc.perform(post("/projects/{projectId}/tasks", dataLoader.projectA1.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"taskHeader\":\"" + taskCommand.getTaskHeader() + "\", " +
                                "\"taskDescription\":\"" + taskCommand.getTaskDescription() + "\", " +
                                "\"due\":\"" + taskCommand.getDue().toString() + "\", " +
                                "\"status\":\"" + taskCommand.getStatus().toString() + "\", " +
                                "\"assignedTo\":[\"" + String.join("\", \"", taskCommand.getAssignedTo()) + "\"]}"))
                .andExpect(status().isOk());

        verify(customOAuth2UserService, Mockito.times(1)).getAuthenticatedUserId(Mockito.any(Authentication.class));
        verify(taskService, times(1)).createTask(taskCommand, dataLoader.projectA1.getId(), 1L);
    }

    @Test
    void testCreateTask_UnAuthorised() throws Exception {
        TaskCommand taskCommand = dataLoader.taskCommand1;

        mockMvc.perform(post("/projects/{projectId}/tasks", dataLoader.projectA1.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"taskHeader\":\"" + taskCommand.getTaskHeader() + "\", " +
                                "\"taskDescription\":\"" + taskCommand.getTaskDescription() + "\", " +
                                "\"due\":\"" + taskCommand.getDue().toString() + "\", " +
                                "\"status\":\"" + taskCommand.getStatus().toString() + "\", " +
                                "\"assignedTo\":[\"" + String.join("\", \"", taskCommand.getAssignedTo()) + "\"]}"))
                .andDo(print())
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", "http://localhost/oauth2/authorization/google"));
    }

    @Test
    @WithMockUser("testUser")
    void testUpdateTask() throws Exception {
        Long requestId = dataLoader.user1.getId();
        TaskCommand taskCommand = dataLoader.taskCommand1;
        Task updatedTask = dataLoader.taskA1;
        updatedTask.setTaskDescription(taskCommand.getTaskDescription());


        given(taskService.updateTask(dataLoader.taskA1.getId(), dataLoader.projectA1.getId(), taskCommand, requestId)).willReturn(updatedTask);
        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class))).thenReturn(requestId);


        mockMvc.perform(put("/projects/{projectId}/tasks/{id}", dataLoader.projectA1.getId(), dataLoader.taskA1.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"taskHeader\":\"" + taskCommand.getTaskHeader() + "\", " +
                                "\"taskDescription\":\"" + taskCommand.getTaskDescription() + "\", " +
                                "\"due\":\"" + taskCommand.getDue().toString() + "\", " +
                                "\"status\":\"" + taskCommand.getStatus().toString() + "\", " +
                                "\"assignedTo\":[\"" + String.join("\", \"", taskCommand.getAssignedTo()) + "\"]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.taskDescription").value(updatedTask.getTaskDescription()));

        verify(customOAuth2UserService, times(1)).getAuthenticatedUserId(any(Authentication.class));
        verify(taskService, times(1)).updateTask(dataLoader.taskA1.getId(), dataLoader.projectA1.getId(), taskCommand, requestId);
    }

    @Test
    void testUpdateTask_UnAuthorised() throws Exception {
        TaskCommand taskCommand = dataLoader.taskCommand1;
        Task updatedTask = dataLoader.taskA1;
        updatedTask.setTaskDescription(taskCommand.getTaskDescription());

        mockMvc.perform(put("/projects/{projectId}/tasks/{id}", dataLoader.projectA1.getId(), dataLoader.taskA1.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"taskHeader\":\"" + taskCommand.getTaskHeader() + "\", " +
                                "\"taskDescription\":\"" + taskCommand.getTaskDescription() + "\", " +
                                "\"due\":\"" + taskCommand.getDue().toString() + "\", " +
                                "\"status\":\"" + taskCommand.getStatus().toString() + "\", " +
                                "\"assignedTo\":[\"" + String.join("\", \"", taskCommand.getAssignedTo()) + "\"]}"))
                .andDo(print())
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", "http://localhost/oauth2/authorization/google"));
    }

    @Test
    @WithMockUser("testUser")
    void testDeleteTask() throws Exception {
        Long requestId = dataLoader.user1.getId();

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class))).thenReturn(requestId);

        mockMvc.perform(delete("/projects/{projectId}/tasks/{id}", dataLoader.projectA1.getId(), dataLoader.taskA1.getId()))
                .andExpect(status().isOk());


        verify(customOAuth2UserService, times(1)).getAuthenticatedUserId(any(Authentication.class));
        verify(taskService, times(1)).deleteTask(dataLoader.taskA1.getId(), dataLoader.projectA1.getId(), requestId);
    }

    @Test
    void testDeleteTask_UnAuthorised() throws Exception {
        mockMvc.perform(delete("/projects/{projectId}/tasks/{id}", dataLoader.projectA1.getId(), dataLoader.taskA1.getId()))
                .andDo(print())
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", "http://localhost/oauth2/authorization/google"));
    }
}

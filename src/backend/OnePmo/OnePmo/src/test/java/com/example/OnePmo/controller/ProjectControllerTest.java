package com.example.OnePmo.controller;

import com.example.OnePmo.dao.UserRepository;
import com.example.OnePmo.mapper.CustomModelMapper;
import com.example.OnePmo.model.command.ProjectCommand;
import com.example.OnePmo.model.dto.ProjectDto;
import com.example.OnePmo.model.dto.UserDto;
import com.example.OnePmo.model.entity.Project;
import com.example.OnePmo.service.CustomOAuth2UserService;
import com.example.OnePmo.service.ProjectService;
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

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class ProjectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TestDataLoader dataLoader;

    @Autowired
    private CustomModelMapper customModelMapper;

    @MockBean
    private UserRepository userRepository;
    @MockBean
    private CustomOAuth2UserService customOAuth2UserService;

    @MockBean
    private ProjectService projectService;

    @BeforeEach
    void setUp() {
        dataLoader.loadProjects();
        dataLoader.loadProjectCommands();
        dataLoader.loadUsers();
    }

    @AfterEach
    void tearDown() {
    }

    @Test
    @WithMockUser("testUser")
    void testGetAllProjects() throws Exception {
        List<ProjectDto> projects = Arrays.asList(
                customModelMapper.toProjectDto(dataLoader.projectA1),
                customModelMapper.toProjectDto(dataLoader.projectA2)
        );
        Long requestId = dataLoader.user1.getId();

        given(projectService.getAllProjects(dataLoader.company1.getId(), requestId)).willReturn(projects);
        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class))).thenReturn(requestId);

        mockMvc.perform(get("/{companyId}/projects", dataLoader.company1.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(projects.size()));
        verify(projectService, times(1)).getAllProjects(dataLoader.company1.getId(), requestId);
        verify(customOAuth2UserService, times(1)).getAuthenticatedUserId(any(Authentication.class));
    }

    @Test
    void testGetAllProjects_Unauthorised() throws Exception {

        mockMvc.perform(get("/{companyId}/projects", dataLoader.company1.getId()))
                .andDo(print())
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", "http://localhost/oauth2/authorization/google"));
    }

    @Test
    @WithMockUser("testUser")
    void testGetProject() throws Exception {
        ProjectDto projectDto = customModelMapper.toProjectDto(dataLoader.projectA1);
        Long requestId = dataLoader.user1.getId();
        Long companyId = dataLoader.company1.getId();

        given(projectService.getProject(dataLoader.projectA1.getId(), requestId)).willReturn(projectDto);
        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class))).thenReturn(requestId);

        mockMvc.perform(get("/{companyId}/projects/{id}", companyId, dataLoader.projectA1.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectName").value(projectDto.getProjectName()))
                .andExpect(jsonPath("$.projectCode").value(projectDto.getProjectCode()));
        verify(projectService, times(1)).getProject(dataLoader.projectA1.getId(), requestId);
        verify(customOAuth2UserService, times(1)).getAuthenticatedUserId(any(Authentication.class));
    }

    @Test
    void testGetProject_UnAuthorised() throws Exception {
        Long companyId = dataLoader.company1.getId();

        mockMvc.perform(get("/{companyId}/projects/{id}", companyId, dataLoader.projectA1.getId()))
                .andDo(print())
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", "http://localhost/oauth2/authorization/google"));
    }

    @Test
    @WithMockUser("testUser")
    void testCreateProject() throws Exception {
        ProjectCommand projectCommand = dataLoader.projectCommand1;
        String email = dataLoader.user1.getEmail();
        Long ownerId = dataLoader.user1.getId();

        // Mock repository and service
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(dataLoader.user1));
        when(customOAuth2UserService.getAuthenticatedUserId(Mockito.any(Authentication.class)))
                .thenReturn(ownerId);
        doNothing().when(projectService).createProject(any(ProjectCommand.class), eq(dataLoader.company2.getId()), anyLong());

        mockMvc.perform(post("/102/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"projectName\":\"" + projectCommand.getProjectName() + "\", \"projectCode\":\"" + projectCommand.getProjectCode() + "\"}"))
                .andExpect(status().isOk());


        Mockito.verify(customOAuth2UserService, Mockito.times(1)).getAuthenticatedUserId(Mockito.any(Authentication.class));
        Mockito.verify(projectService, Mockito.times(1)).createProject(Mockito.any(ProjectCommand.class), Mockito.eq(dataLoader.company2.getId()), anyLong());
    }

    @Test
    void testCreateProject_UnAuthorised() throws Exception {
        ProjectCommand projectCommand = dataLoader.projectCommand1;

        mockMvc.perform(post("/102/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"projectName\":\"" + projectCommand.getProjectName() + "\", \"projectCode\":\"" + projectCommand.getProjectCode() + "\"}"))
                .andDo(print())
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", "http://localhost/oauth2/authorization/google"));
    }

    @Test
    @WithMockUser("testUser")
    void testUpdateProject() throws Exception {

        ProjectCommand projectCommand = dataLoader.projectCommand2;
        Project project = dataLoader.projectA2;
        Long requestId = dataLoader.user1.getId();


        given(projectService.updateProject(dataLoader.projectA2.getId(), dataLoader.company1.getId(), projectCommand, requestId)).willReturn(project);
        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class))).thenReturn(requestId);

        mockMvc.perform(put("/{companyId}/projects/{id}", dataLoader.company1.getId(), dataLoader.projectA2.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"projectName\":\"" + projectCommand.getProjectName() + "\", "
                                + "\"projectCode\":\"" + projectCommand.getProjectCode() + "\", "
                                + "\"description\":\"" + projectCommand.getDescription() + "\", "
                                + "\"projectLead\":" + projectCommand.getProjectLead() + ", "
                                + "\"members\":" + projectCommand.getMembers() + ", "
                                + "\"projectApprover\":" + projectCommand.getProjectApprover() + "}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectName").value(project.getProjectName()))
                .andExpect(jsonPath("$.projectCode").value(project.getProjectCode()));


        verify(customOAuth2UserService, times(1)).getAuthenticatedUserId(any(Authentication.class));
        verify(projectService, Mockito.times(1)).updateProject(dataLoader.projectA2.getId(), dataLoader.company1.getId(), projectCommand, requestId);
    }

    @Test
    void testUpdateProject_UnAuthorised() throws Exception {

        ProjectCommand projectCommand = dataLoader.projectCommand2;

        mockMvc.perform(put("/{companyId}/projects/{id}", dataLoader.company1.getId(), dataLoader.projectA2.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"projectName\":\"" + projectCommand.getProjectName() + "\", "
                                + "\"projectCode\":\"" + projectCommand.getProjectCode() + "\", "
                                + "\"description\":\"" + projectCommand.getDescription() + "\", "
                                + "\"projectLead\":" + projectCommand.getProjectLead() + ", "
                                + "\"members\":" + projectCommand.getMembers() + ", "
                                + "\"projectApprover\":" + projectCommand.getProjectApprover() + "}"))
                .andDo(print())
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", "http://localhost/oauth2/authorization/google"));
    }

    @Test
    @WithMockUser("testUser")
    void testDeleteProject() throws Exception {
        Long requestId = dataLoader.user1.getId();
        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class))).thenReturn(requestId);


        mockMvc.perform(delete("/{companyId}/projects/{id}", dataLoader.company2.getId(), dataLoader.projectB2.getId()))
                .andExpect(status().isOk());

        verify(customOAuth2UserService, times(1)).getAuthenticatedUserId(any(Authentication.class));
        verify(projectService, Mockito.times(1)).deleteProject(dataLoader.projectB2.getId(), dataLoader.company2.getId(), requestId);
    }

    @Test
    void testDeleteProject_UnAuthorised() throws Exception {

        mockMvc.perform(delete("/{companyId}/projects/{id}", dataLoader.company2.getId(), dataLoader.projectB2.getId()))
                .andDo(print())
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", "http://localhost/oauth2/authorization/google"));
    }

    @Test
    @WithMockUser("testUser")
    void testGetProjectUsers() throws Exception {
        Long id = 1L;
        Long companyId = dataLoader.company1.getId();
        UserDto userDto1 = dataLoader.userDto1;
        UserDto userDto2 = dataLoader.userDto2;
        List<UserDto> users = List.of(userDto1, userDto2);
        Long requestId = dataLoader.user1.getId();

        when(projectService.getProjectUsers(id, requestId)).thenReturn(users);
        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class))).thenReturn(requestId);

        mockMvc.perform(get("/{companyId}/projects/{id}/users", companyId, id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(userDto1.getId()))
                .andExpect(jsonPath("$[0].firstName").value(userDto1.getFirstName()))
                .andExpect(jsonPath("$[0].lastName").value(userDto1.getLastName()))
                .andExpect(jsonPath("$[1].id").value(userDto2.getId()))
                .andExpect(jsonPath("$[1].firstName").value(userDto2.getFirstName()))
                .andExpect(jsonPath("$[1].lastName").value(userDto2.getLastName()));

        verify(projectService, Mockito.times(1)).getProjectUsers(id, requestId);
        verify(customOAuth2UserService, times(1)).getAuthenticatedUserId(any(Authentication.class));
    }

    @Test
    void testGetProjectUsers_UnAuthorised() throws Exception {
        Long id = 1L;
        Long companyId = dataLoader.company1.getId();


        mockMvc.perform(get("/{companyId}/projects/{id}/users", companyId, id))
                .andDo(print())
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", "http://localhost/oauth2/authorization/google"));

    }
}

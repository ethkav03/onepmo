package com.example.OnePmo.integration;

import com.example.OnePmo.model.command.ProjectCommand;
import com.example.OnePmo.model.entity.Project;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("postgresTest")
public class ProjectIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TestDataLoader dataLoader;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CustomOAuth2UserService customOAuth2UserService;

    @BeforeEach
    void setup() {
        dataLoader.clearProjects();
        dataLoader.clearCompanies();
        dataLoader.clearUsers();
        dataLoader.loadCompanies();
        dataLoader.loadProjects();
        dataLoader.loadUsers();
    }

    @Test
    @WithMockUser
    @Transactional
    void testGetAllProjects() throws Exception {
        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        dataLoader.company1.setMembers(List.of(dataLoader.user1.getId()));
        dataLoader.saveCompanies();
        dataLoader.projectA1.setCompany(dataLoader.company1);
        dataLoader.projectA2.setCompany(dataLoader.company1);
        dataLoader.saveProjects();

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(dataLoader.user1.getId());

        mockMvc.perform(get("/" + dataLoader.company1.getId() + "/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @WithMockUser
    @Transactional
    void testGetProjectById() throws Exception {
        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        dataLoader.projectA1.setCompany(dataLoader.company1);
        dataLoader.projectA2.setCompany(dataLoader.company1);
        dataLoader.projectA1.setMembers(List.of(dataLoader.user1.getId()));
        dataLoader.saveProjects();

        Long projectId = dataLoader.projectA1.getId();
        Long companyId = dataLoader.company1.getId();

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(dataLoader.user1.getId());

        mockMvc.perform(get("/" + companyId + "/projects/" + projectId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(projectId));
    }

    @Test
    @WithMockUser
    @Transactional
    void testGetProjectUsers() throws Exception {
        dataLoader.saveUsers();
        dataLoader.saveCompanies();
        dataLoader.projectA1.setMembers(List.of(dataLoader.user1.getId(), dataLoader.user2.getId()));
        dataLoader.projectA1.setCompany(dataLoader.company1);
        dataLoader.projectA2.setCompany(dataLoader.company1);

        dataLoader.saveProjects();

        Long projectId = dataLoader.projectA1.getId();
        Long companyId = dataLoader.company1.getId();

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(dataLoader.user1.getId());

        mockMvc.perform(get("/" + companyId + "/projects/" + projectId + "/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @WithMockUser
    @Transactional
    void testCreateProject() throws Exception {
        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        dataLoader.loadProjectCommands();

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(dataLoader.user1.getId());

        mockMvc.perform(post("/" + dataLoader.company1.getId() + "/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dataLoader.projectCommand1)))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser("testUser")
    @Transactional
    void testUpdateProject() throws Exception {
        dataLoader.saveCompanies();
        dataLoader.user1.setCompanyId(dataLoader.company1.getId());
        dataLoader.saveUsers();
        dataLoader.saveCompanies();
        dataLoader.projectA1.setProjectLead(dataLoader.user1.getId());
        dataLoader.projectA1.setCompany(dataLoader.company1);
        dataLoader.projectA2.setCompany(dataLoader.company1);
        dataLoader.saveProjects();

        ProjectCommand updateCommand = ProjectCommand.builder()
                .projectName("Updated Name")
                .projectCode(dataLoader.projectA1.getProjectCode())
                .description(dataLoader.projectA1.getDescription())
                .projectLead(dataLoader.user1.getId())
                .projectApprover(dataLoader.user2.getId())
                .members(List.of(dataLoader.user1.getId(), dataLoader.user2.getId()))
                .build();

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(dataLoader.user1.getId());

        mockMvc.perform(put("/" + dataLoader.company1.getId() + "/projects/" + dataLoader.projectA1.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateCommand)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectName").value("Updated Name"));
    }

    @Test
    @WithMockUser
    @Transactional
    void testDeleteProject() throws Exception {
        dataLoader.saveCompanies();
        dataLoader.user1.setCompanyId(dataLoader.company1.getId());
        dataLoader.user1.setAdmin(true);
        dataLoader.saveUsers();
        dataLoader.company1.setOwnerId(dataLoader.user1.getId());
        dataLoader.company1.setMembers(List.of(dataLoader.user1.getId()));
        dataLoader.saveCompanies();
        dataLoader.projectA1.setCompany(dataLoader.company1);
        dataLoader.projectA2.setCompany(dataLoader.company1);
        dataLoader.saveProjects();

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(dataLoader.user1.getId());

        mockMvc.perform(delete("/" + dataLoader.company1.getId() + "/projects/" + dataLoader.projectA1.getId()))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    @Transactional
    void testGetProject_DoesNotExist() throws Exception {
        mockMvc.perform(get("/" + dataLoader.company1.getId()+ "/projects/9999"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Project with ID 9999 not found"));
    }

    @Test
    @WithMockUser
    @Transactional
    void testGetProject_NotAMember() throws Exception {
        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        dataLoader.company1.setMembers(List.of(dataLoader.user1.getId()));
        dataLoader.saveCompanies();
        dataLoader.projectA1.setCompany(dataLoader.company1);
        dataLoader.projectA2.setCompany(dataLoader.company1);
        dataLoader.saveProjects();

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(dataLoader.user1.getId());

        mockMvc.perform(get("/" + dataLoader.company1.getId()+ "/projects/" + dataLoader.projectA1.getId()))
                .andExpect(status().isForbidden())
                .andExpect(content().string("You are not authorised to view this project"));
    }

    @Test
    @WithMockUser
    @Transactional
    void testCreateProject_WithNoName() throws Exception {
        dataLoader.saveCompanies();
        dataLoader.saveUsers();

        ProjectCommand invalidCommand = ProjectCommand.builder()
                .projectName("")
                .projectCode("C1")
                .description("Test project")
                .build();

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(dataLoader.user1.getId());

        mockMvc.perform(post("/" + dataLoader.company1.getId() + "/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidCommand)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Project name must not be blank"));
    }

    @Test
    @WithMockUser
    @Transactional
    void testDeleteProject_NonAdmin() throws Exception {
        dataLoader.saveCompanies();
        dataLoader.user1.setCompanyId(dataLoader.company1.getId());
        dataLoader.user1.setAdmin(false);
        dataLoader.saveUsers();

        dataLoader.projectA1.setCompany(dataLoader.company1);
        dataLoader.projectA2.setCompany(dataLoader.company1);
        dataLoader.saveProjects();

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(dataLoader.user1.getId());

        mockMvc.perform(delete("/" + dataLoader.company1.getId() + "/projects/" + dataLoader.projectA1.getId()))
                .andExpect(status().isForbidden());
    }

    @Test
    @Transactional
    void testGetAllProjects_withoutAuth() throws Exception {
        mockMvc.perform(get("/" + 1L + "/projects"))
                .andExpect(status().isFound())
                .andExpect(redirectedUrlPattern("**/oauth2/authorization/**"));
    }

    @Test
    @WithMockUser
    @Transactional
    void testCreateProject_withEmptyMembersStillAddsCreator() throws Exception {
        dataLoader.saveCompanies();
        dataLoader.saveUsers();

        ProjectCommand command = ProjectCommand.builder()
                .projectName("Project")
                .projectCode("PJ")
                .description("test")
                .build();

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(dataLoader.user1.getId());

        mockMvc.perform(post("/" + dataLoader.company1.getId() + "/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(command)))
                .andExpect(status().isOk());

    }

    @Test
    @WithMockUser
    @Transactional
    void testCreateProject_DuplicateProjectCode() throws Exception {
        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        dataLoader.loadProjectCommands();

        Project project = dataLoader.projectA1;
        project.setProjectCode("DUP");
        project.setCompany(dataLoader.company1);
        project = dataLoader.saveProject(project);

        ProjectCommand duplicateCommand = ProjectCommand.builder()
                .projectName("New Project")
                .projectCode("DUP")
                .description("Duplicate project code test")
                .build();

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(dataLoader.user1.getId());

        mockMvc.perform(post("/" + dataLoader.company1.getId() + "/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicateCommand)))
                .andExpect(status().isConflict())
                .andExpect(content().string("Project code '" + project.getProjectCode() + "' already exists for this company."));
    }

    @Test
    @WithMockUser
    @Transactional
    void testCreateProject_DuplicateCodeInDifferentCompany() throws Exception {
        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        dataLoader.loadProjectCommands();

        Project project = dataLoader.projectA1;
        project.setProjectCode("DUP");
        project.setCompany(dataLoader.company1);
        project = dataLoader.saveProject(project);

        ProjectCommand duplicateCommand = ProjectCommand.builder()
                .projectName("New Project")
                .projectCode("DUP")
                .description("Duplicate project code test")
                .build();

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(dataLoader.user2.getId());

        mockMvc.perform(post("/" + dataLoader.company2.getId() + "/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicateCommand)))
                .andExpect(status().isOk());
    }
}

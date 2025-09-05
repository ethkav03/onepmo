package com.example.OnePmo.integration;

import com.example.OnePmo.model.command.CompanyCommand;
import com.example.OnePmo.model.dto.AdminRequest;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("postgresTest")
public class CompanyIntegrationTest {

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
        dataLoader.clearCompanies();
        dataLoader.clearUsers();
        dataLoader.loadCompanies();
        dataLoader.loadUsers();
    }

    @Test
    @WithMockUser(username = "testUser")
    @Transactional
    void testGetCompanyById() throws Exception {
        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        dataLoader.company1.setMembers(List.of(dataLoader.user1.getId()));
        dataLoader.saveCompanies();
        Long companyId = dataLoader.company1.getId();
        Long requestId = dataLoader.user1.getId();

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(requestId);

        mockMvc.perform(get("/company/{id}", companyId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(companyId));
    }

    @Test
    @WithMockUser(username = "testUser")
    @Transactional
    void testGetCompanyUsers() throws Exception {
        dataLoader.saveCompanies();
        dataLoader.saveUsers();

        dataLoader.company1.setMembers(List.of(dataLoader.user1.getId(), dataLoader.user2.getId()));
        dataLoader.company1.setOwnerId(dataLoader.user1.getId());

        dataLoader.saveCompanies();
        Long companyId = dataLoader.company1.getId();

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(dataLoader.user1.getId());

        mockMvc.perform(get("/company/{id}/users", companyId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @WithMockUser(username = "testUser")
    @Transactional
    void testAddCompany() throws Exception {
        dataLoader.saveUsers();
        CompanyCommand command = new CompanyCommand("New Company");

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(dataLoader.user1.getId());

        mockMvc.perform(post("/company")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(command)))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "testUser")
    @Transactional
    void testUpdateCompany() throws Exception {
        CompanyCommand command = new CompanyCommand("Updated Name");
        dataLoader.company1.setMembers(List.of(dataLoader.user1.getId()));

        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        Long companyId = dataLoader.company1.getId();
        Long requestId = dataLoader.user1.getId();
        dataLoader.company1.setOwnerId(requestId);
        dataLoader.saveCompanies();

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(dataLoader.user1.getId());

        mockMvc.perform(put("/company/{id}", companyId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(command)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Name"));
    }

    @Test
    @WithMockUser(username = "testUser")
    @Transactional
    void testUpdateMembers_AddingMembers() throws Exception {

        dataLoader.saveUsers();
        dataLoader.company1.setMembers(List.of(dataLoader.user1.getId()));
        dataLoader.company1.setOwnerId(dataLoader.user1.getId());

        dataLoader.saveCompanies();
        dataLoader.user1.setCompanyId(dataLoader.company1.getId());
        dataLoader.user1.setAdmin(true);

        dataLoader.saveUsers();
        dataLoader.saveCompanies();
        Long companyId = dataLoader.company1.getId();
        List<Long> updatedMembers = List.of(dataLoader.user1.getId(),dataLoader.user2.getId());

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(dataLoader.user1.getId());

        mockMvc.perform(put("/company/{id}/members", companyId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedMembers)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.members.length()").value(2));
    }

    @Test
    @WithMockUser(username = "testUser")
    @Transactional
    void testUpdateMembers_RemovingMembers() throws Exception {

        dataLoader.saveUsers();
        dataLoader.company1.setMembers(List.of(dataLoader.user1.getId(), dataLoader.user2.getId()));
        dataLoader.company1.setOwnerId(dataLoader.user1.getId());

        dataLoader.saveCompanies();
        dataLoader.user1.setCompanyId(dataLoader.company1.getId());
        dataLoader.user1.setAdmin(true);

        dataLoader.saveUsers();
        dataLoader.saveCompanies();
        Long companyId = dataLoader.company1.getId();
        List<Long> updatedMembers = List.of(dataLoader.user1.getId());

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(dataLoader.user1.getId());

        mockMvc.perform(put("/company/{id}/members", companyId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedMembers)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.members.length()").value(1));
    }

    @Test
    @WithMockUser(username = "testUser")
    @Transactional
    void testDeleteCompany() throws Exception {
        dataLoader.company1.setOwnerId(dataLoader.user1.getId());
        dataLoader.saveCompanies();
        Long companyId = dataLoader.company1.getId();

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(dataLoader.user1.getId());

        mockMvc.perform(delete("/company/{id}", companyId))
                .andExpect(status().isOk());
    }
    @Test
    @WithMockUser(username = "unauthorizedUser")
    @Transactional
    void testUpdateCompany_NotOwner() throws Exception {
        dataLoader.saveCompanies();
        dataLoader.saveUsers();

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(dataLoader.user2.getId()); // not the owner

        mockMvc.perform(put("/company/{id}", dataLoader.company1.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CompanyCommand("Hacker Attempt"))))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "testUser")
    @Transactional
    void testGetCompany_DoesNotExist() throws Exception {
        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(dataLoader.user1.getId());

        mockMvc.perform(get("/company/{id}", 9999L))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Company with ID 9999 not found"));
    }

    @Test
    @WithMockUser(username = "testUser")
    @Transactional
    void testAddCompany_WithEmptyName() throws Exception {
        dataLoader.saveUsers();

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(dataLoader.user1.getId());

        mockMvc.perform(post("/company")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CompanyCommand(""))))
                .andExpect(status().isBadRequest())
                .andExpect(result ->
                        assertTrue(result.getResolvedException() instanceof IllegalArgumentException))
                .andExpect(result ->
                        assertEquals("Company name must not be null or blank", result.getResolvedException().getMessage()));
    }

    @Test
    @WithMockUser("testUser")
    @Transactional
    void testSetAdmin() throws Exception {
        // Setup users and company
        dataLoader.saveUsers();
        dataLoader.company1.setMembers(List.of(dataLoader.user1.getId(), dataLoader.user2.getId()));
        dataLoader.company1.setOwnerId(dataLoader.user1.getId());
        dataLoader.saveCompanies();

        // Mark the authenticated user as admin of the company
        dataLoader.user1.setAdmin(true);
        dataLoader.user1.setCompanyId(dataLoader.company1.getId());
        dataLoader.user2.setCompanyId(dataLoader.company1.getId());
        dataLoader.saveUsers();

        AdminRequest adminRequest = new AdminRequest();
        adminRequest.setBool(true);
        adminRequest.setUserId(dataLoader.user2.getId());

        Long companyId = dataLoader.company1.getId();
        Long ownerId = dataLoader.user1.getId();

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(ownerId);

        mockMvc.perform(put("/company/{id}/admin", companyId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(adminRequest)))
                .andExpect(status().isOk());

    }

    @Test
    @WithMockUser("testUser")
    @Transactional
    void testSetAdmin_NotPartOfTheCompany() throws Exception {
        // Setup users and company
        dataLoader.saveUsers();
        dataLoader.company1.setMembers(List.of(dataLoader.user1.getId(), dataLoader.user2.getId()));
        dataLoader.company1.setOwnerId(dataLoader.user1.getId());
        dataLoader.saveCompanies();

        // Mark the authenticated user as admin of the company
        dataLoader.user1.setAdmin(true);
        dataLoader.user1.setCompanyId(dataLoader.company1.getId());
        dataLoader.saveUsers();

        AdminRequest adminRequest = new AdminRequest();
        adminRequest.setBool(true);
        adminRequest.setUserId(dataLoader.user2.getId());

        Long companyId = dataLoader.company1.getId();
        Long ownerId = dataLoader.user1.getId();

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(ownerId);

        mockMvc.perform(put("/company/{id}/admin", companyId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(adminRequest)))
                .andExpect(status().isForbidden());

    }


    @Test
    @WithMockUser("testUser")
    @Transactional
    void testSetAdmin_Unauthorized() throws Exception {
        dataLoader.saveUsers();
        dataLoader.company1.setMembers(List.of(dataLoader.user1.getId(), dataLoader.user2.getId(), dataLoader.user3.getId()));
        dataLoader.company1.setOwnerId(dataLoader.user1.getId());
        dataLoader.saveCompanies();

        Long companyId = dataLoader.company1.getId();
        Long userIdToSetAdmin = dataLoader.user2.getId();
        Long requesterId = dataLoader.user3.getId();

        dataLoader.user2.setAdmin(false);
        dataLoader.user3.setAdmin(false);
        dataLoader.user3.setCompanyId(companyId);
        dataLoader.saveUsers();

        AdminRequest adminRequest = new AdminRequest();
        adminRequest.setBool(true);
        adminRequest.setUserId(userIdToSetAdmin);

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class))).thenReturn(requesterId);


        mockMvc.perform(put("/company/{id}/admin", companyId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(adminRequest)))
                .andExpect(status().isForbidden());
    }


}


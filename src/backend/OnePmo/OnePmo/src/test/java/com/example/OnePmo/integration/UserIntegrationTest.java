package com.example.OnePmo.integration;

import com.example.OnePmo.model.dto.UserDto;
import com.example.OnePmo.service.CustomOAuth2UserService;
import com.example.OnePmo.dataLoaders.TestDataLoader;
import com.fasterxml.jackson.core.type.TypeReference;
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
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("postgresTest")
@Transactional
class UserIntegrationTest {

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
        dataLoader.clearUsers();
        dataLoader.loadUsers();
        dataLoader.saveUsers();
    }

    @Test
    @WithMockUser
    void testSearchUsersByEmail() throws Exception {
        MvcResult result = mockMvc.perform(get("/users/search")
                        .param("query", "gmail")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();

        List<UserDto> users = objectMapper.readValue(result.getResponse().getContentAsString(), new TypeReference<>() {});
        assertThat(users).anyMatch(u -> u.getEmail().contains("gmail"));
    }

    @Test
    @WithMockUser
    void testGetUserByEmail() throws Exception {
        String email = dataLoader.user1.getEmail();

        mockMvc.perform(get("/users/email/" + email))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email));
    }

    @Test
    @WithMockUser
    void testGetUserById() throws Exception {
        Long id = dataLoader.user1.getId();

        mockMvc.perform(get("/users/id/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id));
    }

    @Test
    @WithMockUser
    void testGetAuthenticatedUser() throws Exception {
        when(customOAuth2UserService.getAuthenticatedUser(any(Authentication.class)))
                .thenReturn(dataLoader.user1);

        mockMvc.perform(get("/users/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(dataLoader.user1.getId()));

        verify(customOAuth2UserService, times(1)).getAuthenticatedUser(any(Authentication.class));
    }

    @Test
    @WithMockUser
    void testUpdateUserDepartments() throws Exception {
        dataLoader.saveCompanies();

        dataLoader.user1.setCompanyId(dataLoader.company1.getId());
        dataLoader.user2.setCompanyId(dataLoader.company1.getId());
        dataLoader.user1.setAdmin(true);

        dataLoader.saveUsers(); // ID is generated *here*

        Long adminId = dataLoader.user1.getId(); // retrieve after saving
        Long requestUserId = dataLoader.user2.getId();

        List<String> departments = List.of("Engineering", "IT");
        String json = objectMapper.writeValueAsString(departments);

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(adminId);

        mockMvc.perform(put("/users/{id}/department", requestUserId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.departmentNames.length()").value(2))
                .andExpect(jsonPath("$.departmentNames", containsInAnyOrder("Engineering", "IT")));
    }

}


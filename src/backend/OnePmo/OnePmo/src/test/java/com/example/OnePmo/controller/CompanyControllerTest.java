package com.example.OnePmo.controller;

import com.example.OnePmo.dao.UserRepository;
import com.example.OnePmo.mapper.CustomModelMapper;
import com.example.OnePmo.model.command.CompanyCommand;
import com.example.OnePmo.model.dto.AdminRequest;
import com.example.OnePmo.model.dto.CompanyDto;
import com.example.OnePmo.model.dto.UserDto;
import com.example.OnePmo.model.entity.Company;
import com.example.OnePmo.service.CompanyService;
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

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class CompanyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TestDataLoader dataLoader;

    @MockBean
    private CompanyService companyService;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private CustomOAuth2UserService customOAuth2UserService;

    @Autowired
    private CustomModelMapper customModelMapper;

    @BeforeEach
    void setUp() {
        dataLoader.loadCompanies();
        dataLoader.loadUsers();
    }

    @AfterEach
    void tearDown() {
    }

    @Test
    @WithMockUser("testUser")
    void testGetCompanies() throws Exception {
        List<CompanyDto> companies = Arrays.asList(
                customModelMapper.toCompanyDto(dataLoader.company1),
                customModelMapper.toCompanyDto(dataLoader.company2)
        );
        when(companyService.getCompanies()).thenReturn(companies);

        mockMvc.perform(get("/company"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(companies.size()));
        verify(companyService, Mockito.times(1)).getCompanies();
    }

    @Test
    void testGetCompanies_UnAuthorised() throws Exception {

        mockMvc.perform(get("/company"))
                .andDo(print())
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", "http://localhost/oauth2/authorization/google"));
    }

    @Test
    @WithMockUser("testUser")
    void testGetCompany() throws Exception {
        Long id = dataLoader.company1.getId();
        Long ownerId = dataLoader.user1.getId();
        dataLoader.company1.setMembers(List.of(dataLoader.user1.getId()));
        CompanyDto company = customModelMapper.toCompanyDto(dataLoader.company1);

        when(companyService.getCompany(id, ownerId)).thenReturn(company);
        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(ownerId);

        mockMvc.perform(get("/company/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value(company.getName()));


        verify(companyService, times(1)).getCompany(id, ownerId);
    }

    @Test
    void testGetCompany_UnAuthorised() throws Exception {
        Long id = 1L;

        mockMvc.perform(get("/company/{id}", id))
                .andDo(print())
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", "http://localhost/oauth2/authorization/google"));
    }

    @Test
    @WithMockUser("testUser")
    void testGetCompanyUsers() throws Exception {
        Long id = dataLoader.company1.getId();
        Long ownerId = dataLoader.user1.getId();
        dataLoader.company1.setMembers(List.of(dataLoader.user1.getId()));
        UserDto userDto1 = dataLoader.userDto1;
        UserDto userDto2 = dataLoader.userDto2;
        List<UserDto> users = List.of(userDto1, userDto2);

        when(companyService.getCompanyUsers(id, ownerId)).thenReturn(users);
        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class))).thenReturn(ownerId);

        mockMvc.perform(get("/company/{id}/users", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(userDto1.getId()))
                .andExpect(jsonPath("$[0].firstName").value(userDto1.getFirstName()))
                .andExpect(jsonPath("$[0].lastName").value(userDto1.getLastName()))
                .andExpect(jsonPath("$[1].id").value(userDto2.getId()))
                .andExpect(jsonPath("$[1].firstName").value(userDto2.getFirstName()))
                .andExpect(jsonPath("$[1].lastName").value(userDto2.getLastName()));

        verify(companyService, times(1)).getCompanyUsers(id, ownerId);
    }

    @Test
    void testGetCompanyUsers_UnAuthorised() throws Exception {
        Long id = 1L;

        mockMvc.perform(get("/company/{id}/users", id))
                .andDo(print())
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", "http://localhost/oauth2/authorization/google"));
    }

    @Test
    @WithMockUser("testUser")
    void testAddCompany() throws Exception {
        String email = dataLoader.user1.getEmail();
        Long ownerId = dataLoader.user1.getId();

        // Mock repository and service
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(dataLoader.user1));
        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(ownerId);
        // Since addCompany now returns void, use doNothing()
        doNothing().when(companyService).addCompany(any(CompanyCommand.class), Mockito.eq(ownerId));

        mockMvc.perform(post("/company")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"New Company\"}"))
                .andExpect(status().isOk());

        verify(customOAuth2UserService, Mockito.times(1)).getAuthenticatedUserId(any(Authentication.class));
        verify(companyService, Mockito.times(1)).addCompany(any(CompanyCommand.class), Mockito.eq(ownerId));
    }

    @Test
    void testAddCompany_UnAuthorised() throws Exception {

        mockMvc.perform(post("/company")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"New Company\"}"))
                .andDo(print())
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", "http://localhost/oauth2/authorization/google"));
    }

    @Test
    @WithMockUser("testUser")
    void testUpdateCompany() throws Exception {
        Long id = dataLoader.company1.getId();
        Long requestId = dataLoader.user1.getId();
        CompanyCommand command = new CompanyCommand("Updated Company");

        Company updatedCompany = dataLoader.company1;
        updatedCompany.setName("Updated Company");

        // Since updateCompany now returns a Company entity, use it directly
        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class))).thenReturn(requestId);
        given(companyService.updateCompany(id, command, requestId)).willReturn(updatedCompany);

        mockMvc.perform(put("/company/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Updated Company\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Company"));

        verify(customOAuth2UserService, times(1)).getAuthenticatedUserId(any(Authentication.class));
        verify(companyService, Mockito.times(1)).updateCompany(id, command, requestId);
    }

    @Test
    void testUpdateCompany_UnAuthorised() throws Exception {
        Long id = dataLoader.company1.getId();

        mockMvc.perform(put("/company/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Updated Company\"}"))
                .andDo(print())
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", "http://localhost/oauth2/authorization/google"));
    }

    @Test
    @WithMockUser("testUser")
    void testUpdateMembers() throws Exception {
        Long id = dataLoader.company1.getId();
        Long requestId = dataLoader.user1.getId();
        List<Long> userIds = List.of(dataLoader.user1.getId(), dataLoader.user2.getId());

        Company updatedCompany = dataLoader.company1;
        updatedCompany.setMembers(userIds);
        String userIdsJson = "[ " + userIds.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(", ")) + " ]";

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class))).thenReturn(requestId);
        given(companyService.updateMembers(id,userIds, requestId)).willReturn(updatedCompany);

        mockMvc.perform(put("/company/{id}/members", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userIdsJson))
                .andExpect(status().isOk());

        verify(customOAuth2UserService, Mockito.times(1)).getAuthenticatedUserId(any(Authentication.class));
        verify(companyService, Mockito.times(1)).updateMembers(id, userIds, requestId);
    }

    @Test
    void testUpdateMembers_UnAuthorised() throws Exception {
        Long id = dataLoader.company1.getId();
        List<Long> userIds = List.of(dataLoader.user1.getId(), dataLoader.user2.getId());

        Company updatedCompany = dataLoader.company1;
        updatedCompany.setMembers(userIds);
        String userIdsJson = "[ " + userIds.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(", ")) + " ]";


        mockMvc.perform(put("/company/{id}/members", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userIdsJson))
                .andDo(print())
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", "http://localhost/oauth2/authorization/google"));
    }

    @Test
    @WithMockUser("testUser")
    void testSetAdmin() throws Exception {
        Long companyId = dataLoader.company1.getId();
        Long userIdToSetAdmin = dataLoader.user2.getId();
        Long ownerId = dataLoader.user1.getId();

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class))).thenReturn(ownerId);

        AdminRequest request = new AdminRequest();
        request.setUserId(userIdToSetAdmin);
        request.setBool(true);

        doNothing().when(companyService).setAdmin(eq(companyId), any(AdminRequest.class), eq(ownerId));

        mockMvc.perform(put("/company/{id}/admin", companyId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\": " + userIdToSetAdmin + ", \"bool\": true}"))
                .andExpect(status().isOk());

        verify(customOAuth2UserService, times(1)).getAuthenticatedUserId(any(Authentication.class));
        verify(companyService, times(1)).setAdmin(eq(companyId), any(AdminRequest.class), eq(ownerId));
    }

    @Test
    @WithMockUser("testUser")
    void testDeleteCompany() throws Exception {
        Long id = 1L;
        Long requestId = dataLoader.user1.getId();

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class))).thenReturn(requestId);

        mockMvc.perform(delete("/company/{id}", id))
                .andExpect(status().isOk());

        verify(customOAuth2UserService, Mockito.times(1)).getAuthenticatedUserId(any(Authentication.class));
        verify(companyService, Mockito.times(1)).deleteCompany(id, requestId);
    }

    @Test
    void testDeleteCompany_UnAuthorised() throws Exception {
        Long id = 1L;

        mockMvc.perform(delete("/company/{id}", id))
                .andDo(print())
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", "http://localhost/oauth2/authorization/google"));
    }
}


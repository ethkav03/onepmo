package com.example.OnePmo.controller;

import com.example.OnePmo.model.command.DepartmentCommand;
import com.example.OnePmo.model.dto.DepartmentDto;
import com.example.OnePmo.service.CustomOAuth2UserService;
import com.example.OnePmo.service.DepartmentService;
import com.example.OnePmo.dataLoaders.TestDataLoader;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.AfterEach;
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

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class DepartmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DepartmentService departmentService;
    @MockBean
    private CustomOAuth2UserService customOAuth2UserService;

    @Autowired
    private TestDataLoader dataLoader;

    @BeforeEach
    void setUp() {
        dataLoader.loadDepartments();
        dataLoader.loadDepartmentCommands();
        dataLoader.loadUsers();
    }

    @AfterEach
    void tearDown() {
    }

    @Test
    @WithMockUser("testUser")
    void testGetAllDepartments() throws Exception {

        Long requestId = dataLoader.user1.getId();

        given(departmentService.getAllDepartments(dataLoader.company1.getId(), requestId)).willReturn(List.of());
        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(requestId);


        mockMvc.perform(get("/{companyId}/departments", dataLoader.company1.getId()))
                .andExpect(status().isOk());


        verify(departmentService, times(1)).getAllDepartments(dataLoader.company1.getId(), requestId);
    }

    @Test
    void testGetAllDepartments_UnAuthorised() throws Exception {

        mockMvc.perform(get("/{companyId}/departments", dataLoader.company1.getId()))
                .andDo(print())
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", "http://localhost/oauth2/authorization/google"));
    }

    @Test
    @WithMockUser("testUser")
    void testGetDepartment() throws Exception {
        Long requestId = dataLoader.user1.getId();
        Long companyId = dataLoader.company1.getId();

        given(departmentService.getDepartment(dataLoader.departmentA1.getId(), companyId, requestId)).willReturn(new DepartmentDto());
        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(requestId);

        mockMvc.perform(get("/{companyId}/departments/{id}", companyId, dataLoader.departmentA1.getId()))
                .andExpect(status().isOk());

        verify(departmentService, times(1)).getDepartment(dataLoader.departmentA1.getId(), companyId, requestId);
    }

    @Test
    void testGetDepartment_UnAuthorised() throws Exception {
        Long companyId = dataLoader.company1.getId();

        mockMvc.perform(get("/{companyId}/departments/{id}", companyId, dataLoader.departmentA1.getId()))
                .andDo(print())
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", "http://localhost/oauth2/authorization/google"));
    }

    @Test
    @WithMockUser("testUser")
    void testCreateDepartment() throws Exception {
        DepartmentCommand departmentCommand = dataLoader.departmentCommand1;
        Long requestId = dataLoader.user1.getId();

        // Since createDepartment now returns void, we use doNothing()
        doNothing().when(departmentService).createDepartment(departmentCommand, dataLoader.company1.getId(), requestId);
        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(requestId);

        mockMvc.perform(post("/{companyId}/departments", dataLoader.company1.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"" + departmentCommand.getName() + "\"}"))
                .andExpect(status().isOk());

        verify(customOAuth2UserService, times(1)).getAuthenticatedUserId(any(Authentication.class));
        verify(departmentService, times(1)).createDepartment(departmentCommand, dataLoader.company1.getId(), requestId);
    }

    @Test
    void testCreateDepartment_UnAuthorised() throws Exception {
        DepartmentCommand departmentCommand = dataLoader.departmentCommand1;

        mockMvc.perform(post("/{companyId}/departments", dataLoader.company1.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"" + departmentCommand.getName() + "\"}"))
                .andDo(print())
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", "http://localhost/oauth2/authorization/google"));
    }

    @Test
    @WithMockUser("testUser")
    void testUpdateDepartment() throws Exception {
        DepartmentCommand departmentCommand = dataLoader.departmentCommand1;
        DepartmentDto updatedDepartment = dataLoader.departmentDtoA1;
        updatedDepartment.setName(departmentCommand.getName());
        Long requestId = dataLoader.user1.getId();

        // Mock the updateDepartment to return the Department object instead of a DTO
        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class))).thenReturn(requestId);
        given(departmentService.updateDepartment(updatedDepartment.getId(), dataLoader.company1.getId(), departmentCommand, requestId)).willReturn(updatedDepartment);

        mockMvc.perform(put("/{companyId}/departments/{id}", dataLoader.company1.getId(), updatedDepartment.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"" + departmentCommand.getName() + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value(updatedDepartment.getName()));

        verify(customOAuth2UserService, times(1)).getAuthenticatedUserId(any(Authentication.class));
        verify(departmentService, times(1)).updateDepartment(updatedDepartment.getId(), dataLoader.company1.getId(), departmentCommand, requestId);
    }

    @Test
    void testUpdateDepartment_UnAuthorised() throws Exception {
        DepartmentCommand departmentCommand = dataLoader.departmentCommand1;
        DepartmentDto updatedDepartment = dataLoader.departmentDtoA1;
        updatedDepartment.setName(departmentCommand.getName());

        mockMvc.perform(put("/{companyId}/departments/{id}", dataLoader.company1.getId(), updatedDepartment.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"" + departmentCommand.getName() + "\"}"))
                .andDo(print())
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", "http://localhost/oauth2/authorization/google"));
    }

    @Test
    @WithMockUser("testUser")
    void testDeleteDepartment() throws Exception {
        Long requestId = dataLoader.user1.getId();

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class))).thenReturn(requestId);

        mockMvc.perform(delete("/{companyId}/departments/{id}", dataLoader.company1.getId(), dataLoader.departmentA1.getId()))
                .andExpect(status().isOk());

        verify(customOAuth2UserService, times(1)).getAuthenticatedUserId(any(Authentication.class));
        verify(departmentService, times(1)).deleteDepartment(dataLoader.departmentA1.getId(), dataLoader.company1.getId(), requestId);
    }

    @Test
    void testDeleteDepartment_UnAuthorised() throws Exception {
        mockMvc.perform(delete("/{companyId}/departments/{id}", dataLoader.company1.getId(), dataLoader.departmentA1.getId()))
                .andDo(print())
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", "http://localhost/oauth2/authorization/google"));
    }
}


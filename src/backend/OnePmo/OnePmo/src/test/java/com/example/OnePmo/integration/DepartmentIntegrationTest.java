package com.example.OnePmo.integration;

import com.example.OnePmo.model.entity.Department;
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

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("postgresTest")
@Transactional
public class DepartmentIntegrationTest {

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
        dataLoader.clearDepartments();
        dataLoader.clearCompanies();
        dataLoader.clearUsers();
        dataLoader.loadCompanies();
        dataLoader.loadDepartments();
        dataLoader.loadUsers();

    }

    @Test
    @WithMockUser
    void testGetAllDepartments() throws Exception {
        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        dataLoader.company1.setMembers(List.of(dataLoader.user1.getId()));
        dataLoader.saveCompanies();
        Department department1 = dataLoader.departmentA1;
        Department department2 = dataLoader.departmentA2;
        department1.setCompany(dataLoader.company1);
        department2.setCompany(dataLoader.company1);
        department1 = dataLoader.saveDepartment(department1);
        department2 = dataLoader.saveDepartment(department2);

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(dataLoader.user1.getId());

        mockMvc.perform(get("/" + dataLoader.company1.getId() + "/departments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].name", is(department1.getName())))
                .andExpect(jsonPath("$[1].name", is(department2.getName())));
    }


    @Test
    @WithMockUser
    void testGetDepartmentById() throws Exception {
        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        dataLoader.company1.setMembers(List.of(dataLoader.user1.getId()));
        dataLoader.saveCompanies();
        Department department = dataLoader.departmentA1;
        department.setCompany(dataLoader.company1);
        department = dataLoader.saveDepartment(department);

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(dataLoader.user1.getId());

        mockMvc.perform(get("/" + dataLoader.company1.getId() +"/departments/" + department.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(department.getId()))
                .andExpect(jsonPath("$.name").value(department.getName()));
    }


    @Test
    @WithMockUser
    void testCreateDepartment() throws Exception {
        dataLoader.saveCompanies();
        dataLoader.user1.setAdmin(true);
        dataLoader.user1.setCompanyId(dataLoader.company1.getId());
        dataLoader.saveUsers();
        dataLoader.loadDepartmentCommands();

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(dataLoader.user1.getId());

        mockMvc.perform(post("/" + dataLoader.company1.getId() + "/departments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dataLoader.departmentCommand1)))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void testUpdateDepartment() throws Exception {
        dataLoader.loadDepartmentCommands();
        dataLoader.saveCompanies();
        dataLoader.user1.setCompanyId(dataLoader.company1.getId());
        dataLoader.user1.setAdmin(true);
        dataLoader.saveUsers();
        dataLoader.company1.setOwnerId(dataLoader.user1.getId());
        dataLoader.saveCompanies();
        Department department = dataLoader.departmentA1;
        department.setCompany(dataLoader.company1);
        department = dataLoader.saveDepartment(department);

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(dataLoader.user1.getId());

        mockMvc.perform(put("/" + dataLoader.company1.getId() + "/departments/" + department.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dataLoader.departmentCommand1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Sales"));
    }

    @Test
    @WithMockUser
    void testDeleteDepartment() throws Exception {
        dataLoader.saveCompanies();
        dataLoader.user1.setCompanyId(dataLoader.company1.getId());
        dataLoader.saveUsers();
        dataLoader.company1.setOwnerId(dataLoader.user1.getId());
        dataLoader.company1.setMembers(List.of(dataLoader.user1.getId()));
        dataLoader.saveCompanies();
        Department department = dataLoader.departmentA1;
        department.setCompany(dataLoader.company1);
        department = dataLoader.saveDepartment(department);

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(dataLoader.user1.getId());
        mockMvc.perform(delete("/" + dataLoader.company1.getId() + "/departments/" + department.getId()))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void testGetDepartmentById_DoesNotExist() throws Exception {
        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        dataLoader.company1.setMembers(List.of(dataLoader.user1.getId()));
        dataLoader.saveCompanies();

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(dataLoader.user1.getId());

        mockMvc.perform(get("/" + dataLoader.company1.getId() + "/departments/9999"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Department with ID 9999 not found"));
    }

    @Test
    @WithMockUser
    void testGetDepartmentById_CompanyDoesNotExist() throws Exception {
        mockMvc.perform(get("/" + dataLoader.company1.getId() + "/departments/9999"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Company with ID " + dataLoader.company1.getId() + " not found"));
    }

    @Test
    @Transactional
    void testGetAllDepartments_withoutAuth() throws Exception {
        mockMvc.perform(get("/" + 1L + "/departments"))
                .andExpect(status().isFound())
                .andExpect(redirectedUrlPattern("**/oauth2/authorization/**"));
    }
    @Test
    @WithMockUser
    void testGetAllDepartments_NotMemberOfCompany() throws Exception {
        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        Department department1 = dataLoader.departmentA1;
        Department department2 = dataLoader.departmentA2;
        department1.setCompany(dataLoader.company1);
        department2.setCompany(dataLoader.company1);
        department1 = dataLoader.saveDepartment(department1);
        department2 = dataLoader.saveDepartment(department2);

        mockMvc.perform(get("/" + dataLoader.company1.getId() + "/departments"))
                .andExpect(status().isForbidden())
                .andExpect(content().string("You are not authorised to view these departments"));
    }

}


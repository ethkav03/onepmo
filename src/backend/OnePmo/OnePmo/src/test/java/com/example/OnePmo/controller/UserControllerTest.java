package com.example.OnePmo.controller;

import com.example.OnePmo.model.command.CompanyCommand;
import com.example.OnePmo.model.dto.UserDto;
import com.example.OnePmo.model.entity.User;
import com.example.OnePmo.model.entity.User.UserBuilder;
import com.example.OnePmo.service.CustomOAuth2UserService;
import com.example.OnePmo.service.UserService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.AfterEach;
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
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @MockBean
    private CustomOAuth2UserService customOAuth2UserService;

    private ObjectMapper objectMapper;

    @AfterEach
    void tearDown() {
    }

    @Test
    @WithMockUser("testUser")
    void testGetUserByEmail() throws Exception {

        String email = "test@example.com";
        UserDto userDto = new UserDto();
        userDto.setEmail(email);
        userDto.setFirstName("John");
        userDto.setLastName("Doe");

        given(userService.findByEmail(email)).willReturn(userDto);


        mockMvc.perform(get("/users/email/{email}", email)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.lastName").value("Doe"));


        verify(userService, times(1)).findByEmail(email);
    }

    @Test
    void testGetUserByEmail_UnAuthorised() throws Exception {

        String email = "test@example.com";

        mockMvc.perform(get("/users/email/{email}", email)
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", "http://localhost/oauth2/authorization/google"));
    }

    @Test
    @WithMockUser("testUser")
    void testSearchUsersByEmail() throws Exception {
        objectMapper = new ObjectMapper();

        UserDto dto = UserDto.builder().email("test@example.com").build();
        when(userService.searchUsersByEmail("test")).thenReturn(List.of(dto));

        MvcResult result = mockMvc.perform(get("/users/search")
                        .param("query", "test")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();

        String jsonResponse = result.getResponse().getContentAsString();
        List<UserDto> users = objectMapper.readValue(jsonResponse, new TypeReference<List<UserDto>>() {});

        assertEquals(1, users.size());
        assertEquals("test@example.com", users.get(0).getEmail());

        verify(userService, times(1)).searchUsersByEmail("test");
    }

    @Test
    @WithMockUser("testUser")
    void testGetUserById() throws Exception {

        Long id = 1L;
        UserDto userDto = new UserDto();
        userDto.setId(id);
        userDto.setFirstName("John");
        userDto.setLastName("Doe");

        given(userService.findById(id)).willReturn(userDto);


        mockMvc.perform(get("/users/id/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.lastName").value("Doe"));


        verify(userService, times(1)).findById(id);
    }

    @Test
    void testGetUserById_UnAuthorised() throws Exception {

        Long id = 1L;

        mockMvc.perform(get("/users/id/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", "http://localhost/oauth2/authorization/google"));
    }

    @Test
    @WithMockUser("testUser")
    void testUpdateUserDepartments() throws Exception {

        String email = "test@example.com";
        Long requestId = 1L;
        Long id = 2L;
        List<String> departments = List.of("HR", "Sales");
        UserDto userDto = new UserDto();
        userDto.setEmail(email);
        userDto.setFirstName("John");
        userDto.setLastName("Doe");
        userDto.setDepartmentNames(departments);

        given(userService.updateDepartments(id, departments, requestId)).willReturn(userDto);
        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class))).thenReturn(requestId);


        String departmentsJson = new ObjectMapper().writeValueAsString(departments);

        mockMvc.perform(put("/users/{id}/department", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(departmentsJson))
                .andExpect(status().isOk());

        verify(userService, times(1)).updateDepartments(id, departments,requestId);
    }

    @Test
    void testUpdateUserDepartments_UnAuthorised() throws Exception {

        Long id = 1L;
        List<String> departments = List.of("HR", "Sales");

        String departmentsJson = new ObjectMapper().writeValueAsString(departments);

        mockMvc.perform(put("/users/{id}/department", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(departmentsJson))
                .andDo(print())
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", "http://localhost/oauth2/authorization/google"));
    }

    @Test
    @WithMockUser("testUser")
    void testGetUserSignedInUsersEmail() throws Exception {
        String email = "johndoe@gmail.com";
        User user = User.builder()
                .email(email)
                .companyId(1L)
                .id(30L)
                .firstName("John")
                .lastName("Doe").build();

        when(customOAuth2UserService.getAuthenticatedUser(any(Authentication.class)))
                .thenReturn(user);

        mockMvc.perform(get("/users/me")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(customOAuth2UserService, Mockito.times(1)).getAuthenticatedUser(any(Authentication.class));
    }
}

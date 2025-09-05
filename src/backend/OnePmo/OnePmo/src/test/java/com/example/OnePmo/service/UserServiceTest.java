package com.example.OnePmo.service;

import com.example.OnePmo.dao.UserRepository;
import com.example.OnePmo.mapper.CustomModelMapper;
import com.example.OnePmo.model.dto.UserDto;
import com.example.OnePmo.model.entity.User;
import com.example.OnePmo.dataLoaders.TestDataLoader;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;

import java.nio.file.AccessDeniedException;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class UserServiceTest {

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private CustomModelMapper mapper;

    @Autowired
    private TestDataLoader dataLoader;

    @Autowired
    private UserService userService;

    @BeforeEach
    void setUp() {
        dataLoader.loadUsers();
    }

    @AfterEach
    void tearDown() {
    }


    @Test
    void testSearchUsersByEmail() {
        String query = "test";
        User user = User.builder().email("test@example.com").build();
        UserDto userDto = UserDto.builder().email("test@example.com").build();

        when(userRepository.findByEmailContainingIgnoreCase(query)).thenReturn(List.of(user));
        when(mapper.toUserDto(user)).thenReturn(userDto);

        List<UserDto> result = userService.searchUsersByEmail(query);

        assertEquals(1, result.size());
        assertEquals("test@example.com", result.get(0).getEmail());

        verify(userRepository, times(1)).findByEmailContainingIgnoreCase(query);
        verify(mapper, times(1)).toUserDto(user);
    }

    @Test
    void testFindByEmail() {
        String email = dataLoader.user1.getEmail();
        given(userRepository.findByEmail(email)).willReturn(Optional.of(dataLoader.user1));
        when(mapper.toUserDto(dataLoader.user1)).thenReturn(dataLoader.userDto1);

        UserDto result = userService.findByEmail(email);

        assertThat(result).isEqualTo(dataLoader.userDto1);
        verify(userRepository, times(1)).findByEmail(email);
        verify(mapper, times(1)).toUserDto(dataLoader.user1);
    }

    @Test
    void testFindByEmail_UserNotFound() {
        String invalidEmail = "nonexistent@example.com";
        given(userRepository.findByEmail(invalidEmail)).willReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> userService.findByEmail(invalidEmail));
    }

    @Test
    void testFindById() {
        Long id = dataLoader.user1.getId();
        given(userRepository.findById(id)).willReturn(Optional.of(dataLoader.user1));
        when(mapper.toUserDto(dataLoader.user1)).thenReturn(dataLoader.userDto1);

        UserDto result = userService.findById(id);

        assertThat(result).isEqualTo(dataLoader.userDto1);
        verify(userRepository, times(1)).findById(id);
        verify(mapper, times(1)).toUserDto(dataLoader.user1);    }

    @Test
    void testFindById_UserNotFound() {
        Long invalidId = 9999L;
        given(userRepository.findById(invalidId)).willReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> userService.findById(invalidId));
    }

    @Test
    void testUpdatingDepartment() throws AccessDeniedException {

        User requestUser = dataLoader.user1;
        requestUser.setAdmin(true);
        requestUser.setCompanyId(10L);
        User user = dataLoader.user2;
        user.setCompanyId(10L);
        UserDto userDto = dataLoader.userDto2;
        userDto.setCompanyId(10L);
        List<String> departments = List.of("HR", "Sales");
        user.setDepartmentNames(departments);
        userDto.setDepartmentNames(departments);

        given(userRepository.findById(user.getId())).willReturn(Optional.of(user));
        given(userRepository.findById(requestUser.getId())).willReturn(Optional.of(requestUser));
        given(userRepository.save(user)).willReturn(user);

        when(mapper.toUserDto(user)).thenReturn(userDto);

        UserDto result = userService.updateDepartments(user.getId(), departments, requestUser.getId());

        assertThat(result).isNotNull().isEqualTo(userDto);
        verify(userRepository, times(1)).findById(dataLoader.user2.getId());
        verify(userRepository, times(1)).findById(dataLoader.user1.getId());
        verify(userRepository, times(1)).save(user);
    }

    @Test
    void testUpdatingDepartmentNotAnAdmin() throws AccessDeniedException {

        User requestUser = dataLoader.user1;
        requestUser.setAdmin(false);
        requestUser.setCompanyId(10L);
        User user = dataLoader.user2;
        user.setCompanyId(10L);
        List<String> departments = List.of("HR", "Sales");



        given(userRepository.findById(requestUser.getId())).willReturn(Optional.of(requestUser));

        AccessDeniedException exception = assertThrows(AccessDeniedException.class,
                () -> userService.updateDepartments(user.getId(), departments, requestUser.getId()));
        assertEquals("You are not authorised to edit this user", exception.getMessage());

        verify(userRepository, times(1)).findById(dataLoader.user1.getId());

    }

    @Test
    void testUpdatingDepartment_MemberOfADifferentCompany() throws AccessDeniedException {

        User requestUser = dataLoader.user1;
        requestUser.setAdmin(true);
        requestUser.setCompanyId(11L);
        User user = dataLoader.user2;
        user.setCompanyId(10L);
        List<String> departments = List.of("HR", "Sales");
        user.setDepartmentNames(departments);


        given(userRepository.findById(user.getId())).willReturn(Optional.of(user));
        given(userRepository.findById(requestUser.getId())).willReturn(Optional.of(requestUser));

        AccessDeniedException exception = assertThrows(AccessDeniedException.class,
                () -> userService.updateDepartments(user.getId(), departments, requestUser.getId()));
        assertEquals("You are not part of the same company", exception.getMessage());

        verify(userRepository, times(1)).findById(dataLoader.user2.getId());
        verify(userRepository, times(1)).findById(dataLoader.user1.getId());

    }
}


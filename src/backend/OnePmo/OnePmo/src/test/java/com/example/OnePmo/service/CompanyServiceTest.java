package com.example.OnePmo.service;

import com.example.OnePmo.dao.CompanyRepository;
import com.example.OnePmo.dao.ProjectRepository;
import com.example.OnePmo.dao.UserRepository;
import com.example.OnePmo.database.CustomUserQueries;
import com.example.OnePmo.mapper.CustomModelMapper;
import com.example.OnePmo.model.command.CompanyCommand;
import com.example.OnePmo.model.dto.AdminRequest;
import com.example.OnePmo.model.dto.CompanyDto;
import com.example.OnePmo.model.dto.UserDto;
import com.example.OnePmo.model.entity.Company;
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
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.ActiveProfiles;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
public class CompanyServiceTest {

    @MockBean
    private CompanyRepository companyRepository;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private ProjectRepository projectRepository;

    @MockBean
    private CustomUserQueries userQueries;
    @MockBean
    private CustomModelMapper mapper;

    @Autowired
    private CompanyService companyService;


    @Autowired
    private TestDataLoader dataLoader;

    @BeforeEach
    void setUp() {
        dataLoader.loadCompanies();
        dataLoader.loadUsers();
    }

    @AfterEach
    void tearDown() {
    }

    @Test
    void testGetCompanies() {
        List<Company> companies = Arrays.asList(dataLoader.company1, dataLoader.company2);
        List<CompanyDto> companyDtos = Arrays.asList(
                dataLoader.companyDto1,
                dataLoader.companyDto2
        );
        given(companyRepository.findAll()).willReturn(companies);
        given(mapper.toCompanyDto(dataLoader.company1)).willReturn(dataLoader.companyDto1);
        given(mapper.toCompanyDto(dataLoader.company2)).willReturn(dataLoader.companyDto2);


        List<CompanyDto> result = companyService.getCompanies();
        assertThat(result).isNotNull();
        assertThat(result.size()).isGreaterThan(1);
        assertEquals(companyDtos, result);

        verify(companyRepository, times(1)).findAll();
        verify(mapper, times(1)).toCompanyDto(dataLoader.company1);
        verify(mapper, times(1)).toCompanyDto(dataLoader.company2);
    }

    @Test
    void testGetCompany() {
        Long id = dataLoader.company1.getId();
        Long requestId = dataLoader.user1.getId();
        dataLoader.company1.setMembers(List.of(dataLoader.user1.getId()));

        given(companyRepository.findById(id)).willReturn(Optional.of(dataLoader.company1));
        given(mapper.toCompanyDto(dataLoader.company1)).willReturn(dataLoader.companyDto1);


        CompanyDto result = companyService.getCompany(id, requestId);

        assertThat(result).isNotNull();
        assertEquals(dataLoader.companyDto1, result);

        verify(companyRepository, times(1)).findById(id);
        verify(mapper, times(1)).toCompanyDto(dataLoader.company1);
    }


    @Test
    void testGetCompany_NotFound() {
        Long id = 999L;
        Long requestId = dataLoader.user1.getId();

        given(companyRepository.findById(id)).willReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> companyService.getCompany(id,requestId));

        verify(companyRepository, times(1)).findById(id);
    }

    @Test
    void testGetCompany_NotAMember() {
        User user1 = dataLoader.user1;
        User user3 = dataLoader.user3;

        Company company = dataLoader.company1;
        company.setMembers(List.of(user1.getId()));
        Long id = company.getId();
        Long requestId = user3.getId();

        given(companyRepository.findById(id)).willReturn(Optional.of(company));

        AccessDeniedException exception = assertThrows(AccessDeniedException.class,
                () -> companyService.getCompany(id, requestId));
        assertEquals("You are not authorised to view this company", exception.getMessage());

        verify(companyRepository, times(1)).findById(company.getId());
    }

    @Test
    void testAddCompany() {
        CompanyCommand command = new CompanyCommand("New Company");
        Company updatedCompany = new Company();
        updatedCompany.setId(1L);
        updatedCompany.setName(command.getName());
        User owner = new User();
        owner.setId(101L);

        given(userRepository.findById(101L)).willReturn(Optional.of(owner));
        given(companyRepository.save(any(Company.class))).willReturn(updatedCompany);
        companyService.addCompany(command, 101L);

        verify(companyRepository, times(1)).save(any(Company.class));
        verify(userRepository, times(1)).findById(101L);

        assertEquals(1L, owner.getCompanyId());
        assertTrue(owner.isAdmin());
    }

    @Test
    void testUpdateCompany() {
        Long id = dataLoader.company1.getId();
        Long requestId = dataLoader.user1.getId();
        dataLoader.company1.setOwnerId(requestId);
        CompanyCommand command = new CompanyCommand("New Name");
        Company updatedCompany = dataLoader.company1;
        updatedCompany.setName("New Name");

        given(companyRepository.findById(id)).willReturn(Optional.of(dataLoader.company1));
        given(companyRepository.save(dataLoader.company1)).willReturn(updatedCompany);
        given(mapper.toCompany(command)).willReturn(updatedCompany);

        Company result = companyService.updateCompany(id, command, requestId);

        assertEquals(updatedCompany, result);
        verify(companyRepository, times(1)).findById(id);
        verify(companyRepository, times(1)).save(dataLoader.company1);
    }

    @Test
    void testUpdateCompany_NotCompanyOwner() {
        Long id = dataLoader.company1.getId();
        Long requestId = dataLoader.user2.getId();
        CompanyCommand command = new CompanyCommand("New Name");
        Company updatedCompany = dataLoader.company1;
        updatedCompany.setName("New Name");

        given(companyRepository.findById(id)).willReturn(Optional.of(dataLoader.company1));
        given(companyRepository.save(dataLoader.company1)).willReturn(updatedCompany);

        AccessDeniedException exception = assertThrows(AccessDeniedException.class,
                () -> companyService.updateCompany(id, command, requestId));
        assertEquals("You are not authorised to update this company.", exception.getMessage());
        verify(companyRepository, times(1)).findById(id);
    }


    @Test
    void testUpdateMembers() {
        Long companyId = dataLoader.company1.getId();
        Long requestId =dataLoader.user1.getId();
        List<Long> members = List.of(dataLoader.user1.getId(), dataLoader.user2.getId());
        List<Long> updatedMembers = List.of(dataLoader.user1.getId(), dataLoader.user3.getId());

        Company company = dataLoader.company1;
        company.setMembers(members);

        Company updatedCompany = new Company().builder()
                .id(companyId)
                .name(dataLoader.company1.getName())
                .ownerId(dataLoader.company1.getOwnerId())
                .members(updatedMembers)
                .build();

        given(companyRepository.findById(companyId)).willReturn(Optional.of(company));
        given(userRepository.findById(requestId)).willReturn(Optional.of(dataLoader.user1));
        doNothing().when(userQueries).addCompanyToUsers(updatedMembers, companyId);
        doNothing().when(userQueries).removeCompanyFromUsers(members);
        doNothing().when(projectRepository).nullifyProjectLeads(companyId, members);
        doNothing().when(projectRepository).nullifyProjectApprovers(companyId, members);
        doNothing().when(projectRepository).removeMembersFromProjects(companyId, members);
        given(companyRepository.save(updatedCompany)).willReturn(updatedCompany);

        Company result = companyService.updateMembers(companyId, updatedMembers, requestId);

        assertEquals(updatedMembers, result.getMembers());
        verify(companyRepository, times(1)).findById(companyId);
        verify(userRepository, times(1)).findById(requestId);
        verify(projectRepository, times(1)).nullifyProjectLeads(companyId, List.of(dataLoader.user2.getId()));
        verify(projectRepository, times(1)).nullifyProjectApprovers(companyId, List.of(dataLoader.user2.getId()));
        verify(projectRepository, times(1)).removeMembersFromProjects(companyId, List.of(dataLoader.user2.getId()));
        verify(userQueries, times(1)).addCompanyToUsers(List.of(dataLoader.user3.getId()), companyId);
        verify(userQueries, times(1)).removeCompanyFromUsers(List.of(dataLoader.user2.getId()));
        verify(companyRepository, times(1)).save(company);
    }

    @Test
    void testUpdateMembers_RemoveOwner() {
        Long companyId = dataLoader.company1.getId();
        Long requestId = dataLoader.user1.getId();
        List<Long> members = List.of(dataLoader.user1.getId());
        List<Long> updatedMembers = List.of(dataLoader.user2.getId(), dataLoader.user3.getId());

        Company company = dataLoader.company1;
        company.setOwnerId(requestId);
        company.setMembers(members);

        given(companyRepository.findById(companyId)).willReturn(Optional.of(company));
        given(userRepository.findById(requestId)).willReturn(Optional.of(dataLoader.user1));


        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> companyService.updateMembers(companyId, updatedMembers, requestId));
        assertEquals("You cannot remove the company owner", exception.getMessage());

        verify(companyRepository, times(1)).findById(companyId);
        verify(userRepository, times(1)).findById(requestId);
    }

    @Test
    void testUpdateMembers_NoNewMembers() {
        Long companyId = dataLoader.company1.getId();
        Long requestId =dataLoader.user1.getId();
        List<Long> members = List.of(dataLoader.user1.getId());

        Company company = dataLoader.company1;
        company.setMembers(members);

        given(companyRepository.findById(companyId)).willReturn(Optional.of(company));
        given(userRepository.findById(requestId)).willReturn(Optional.of(dataLoader.user1));

        Company result = companyService.updateMembers(companyId, members, requestId);

        assertEquals(members, result.getMembers());
        verify(companyRepository, times(1)).findById(companyId);
        verify(userRepository, times(1)).findById(requestId);
    }

    @Test
    void testUpdateMembers_NotAdmin() {
        Long companyId = dataLoader.company1.getId();
        Long requestId =dataLoader.user2.getId();
        dataLoader.user2.setCompanyId(companyId);
        dataLoader.user2.setAdmin(false);
        List<Long> members = List.of(dataLoader.user1.getId());
        List<Long> updatedMembers = List.of(dataLoader.user2.getId(), dataLoader.user3.getId());

        Company company = dataLoader.company1;
        company.setMembers(members);

        given(companyRepository.findById(companyId)).willReturn(Optional.of(company));
        given(userRepository.findById(requestId)).willReturn(Optional.of(dataLoader.user2));

        AccessDeniedException exception = assertThrows(AccessDeniedException.class,
                () -> companyService.updateMembers(companyId, updatedMembers, requestId));
        assertEquals("You are not authorised to update this companies members.", exception.getMessage());

        verify(companyRepository, times(1)).findById(companyId);
        verify(userRepository, times(1)).findById(requestId);
    }

    @Test
    void testUpdateMembers_NotPartOfTheCompany() {
        Long companyId = dataLoader.company1.getId();
        Long requestId =dataLoader.user3.getId();
        dataLoader.user3.setAdmin(true);
        List<Long> members = List.of(dataLoader.user1.getId());
        List<Long> updatedMembers = List.of(dataLoader.user2.getId(), dataLoader.user3.getId());

        Company company = dataLoader.company1;
        company.setMembers(members);

        given(companyRepository.findById(companyId)).willReturn(Optional.of(company));
        given(userRepository.findById(requestId)).willReturn(Optional.of(dataLoader.user2));

        AccessDeniedException exception = assertThrows(AccessDeniedException.class,
                () -> companyService.updateMembers(companyId, updatedMembers, requestId));
        assertEquals("You are not authorised to update this companies members.", exception.getMessage());

        verify(companyRepository, times(1)).findById(companyId);
        verify(userRepository, times(1)).findById(requestId);
    }

    @Test
    void testSetAdmin() {
        Long companyId = dataLoader.company1.getId();
        Long ownerId = dataLoader.user1.getId();
        Long userIdToUpdate = dataLoader.user2.getId();

        dataLoader.user1.setAdmin(true);
        dataLoader.user1.setCompanyId(companyId);
        dataLoader.user2.setAdmin(false);

        AdminRequest request = new AdminRequest();
        request.setUserId(userIdToUpdate);
        request.setBool(true);

        given(userRepository.findById(ownerId)).willReturn(Optional.of(dataLoader.user1));
        given(companyRepository.findById(companyId)).willReturn(Optional.of(dataLoader.company1));
        given(userRepository.findById(userIdToUpdate)).willReturn(Optional.of(dataLoader.user2));
        given(userRepository.save(dataLoader.user2)).willReturn(dataLoader.user2);

        companyService.setAdmin(companyId, request, ownerId);

        assertTrue(dataLoader.user2.isAdmin());
        verify(userRepository, times(1)).findById(ownerId);
        verify(companyRepository, times(1)).findById(companyId);
        verify(userRepository, times(1)).findById(userIdToUpdate);
        verify(userRepository, times(1)).save(dataLoader.user2);
    }

    @Test
    void testSetAdmin_RemoveOwner() {
        Long companyId = dataLoader.company1.getId();
        Long requestId = dataLoader.user2.getId();
        Long userIdToUpdate = dataLoader.user1.getId();

        dataLoader.user1.setAdmin(true);
        dataLoader.user2.setAdmin(true);
        dataLoader.user1.setCompanyId(companyId);
        dataLoader.user2.setCompanyId(companyId);

        AdminRequest request = new AdminRequest();
        request.setUserId(userIdToUpdate);
        request.setBool(false);

        given(userRepository.findById(requestId)).willReturn(Optional.of(dataLoader.user2));
        given(companyRepository.findById(companyId)).willReturn(Optional.of(dataLoader.company1));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> companyService.setAdmin(companyId, request, requestId));
        assertEquals("You cannot edit the company owner", exception.getMessage());


        verify(userRepository, times(1)).findById(requestId);
        verify(companyRepository, times(1)).findById(companyId);
    }

    @Test
    void testSetAdmin_UserNotFound() {
        Long companyId = dataLoader.company1.getId();
        Long ownerId = dataLoader.user1.getId();
        Long missingUserId = 999L;

        dataLoader.user1.setAdmin(true);
        dataLoader.user1.setCompanyId(companyId);

        AdminRequest request = new AdminRequest();
        request.setUserId(missingUserId);
        request.setBool(true);

        given(userRepository.findById(ownerId)).willReturn(Optional.of(dataLoader.user1));
        given(companyRepository.findById(companyId)).willReturn(Optional.of(dataLoader.company1));
        given(userRepository.findById(missingUserId)).willReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> {
            companyService.setAdmin(companyId, request, ownerId);
        });

        verify(userRepository, times(1)).findById(ownerId);
        verify(userRepository, times(1)).findById(missingUserId);
        verify(companyRepository, times(1)).findById(companyId);
        verify(userRepository, times(0)).save(any());
    }


    @Test
    void testDeleteCompany() {
        Long id = dataLoader.company1.getId();
        Long requestId = dataLoader.user1.getId();
        dataLoader.company1.setOwnerId(requestId);

        given(companyRepository.findById(id)).willReturn(Optional.of(dataLoader.company1));


        companyService.deleteCompany(id, requestId);

        verify(companyRepository, times(1)).findById(id);
        verify(companyRepository, times(1)).deleteById(id);
    }

    @Test
    void testDeleteCompany_NotOwner() {
        Long id = dataLoader.company1.getId();
        Long requestId = dataLoader.user2.getId();


        given(companyRepository.findById(id)).willReturn(Optional.of(dataLoader.company1));


        AccessDeniedException exception = assertThrows(AccessDeniedException.class,
                () -> companyService.deleteCompany(id, requestId));
        assertEquals("You are not authorised to delete this company.", exception.getMessage());

        verify(companyRepository, times(1)).findById(id);
    }

    @Test
    void testGetCompanyUsers() {
        User user1 = dataLoader.user1;
        User user2 = dataLoader.user2;

        List<Long> memberIds = List.of(user1.getId(), user2.getId());

        Company company = dataLoader.company1;
        company.setMembers(memberIds);

        List<User> users = List.of(user1, user2);

        UserDto userDto1 = dataLoader.userDto1;
        UserDto userDto2 = dataLoader.userDto2;
        List<UserDto> userDtos = List.of(userDto1, userDto2);
        Long requestId = dataLoader.user1.getId();


        given(companyRepository.findById(company.getId())).willReturn(Optional.of(company));
        given(userRepository.findAllById(memberIds)).willReturn(users);
        given(mapper.toUserDtoList(users)).willReturn(userDtos);


        List<UserDto> result = companyService.getCompanyUsers(company.getId(), requestId);

        verify(companyRepository, times(1)).findById(company.getId());
        verify(userRepository, times(1)).findAllById(memberIds);
        verify(mapper, times(1)).toUserDtoList(users);

        assertEquals(2, result.size());
        assertEquals(userDtos, result);
    }

    @Test
    void testGetCompanyUsers_NotAMember() {
        User user1 = dataLoader.user1;
        User user2 = dataLoader.user2;
        User user3 = dataLoader.user3;

        List<Long> memberIds = List.of(user3.getId(), user2.getId());

        Company company = dataLoader.company1;
        company.setMembers(memberIds);
        Long requestId = user1.getId();


        given(companyRepository.findById(company.getId())).willReturn(Optional.of(company));


        AccessDeniedException exception = assertThrows(AccessDeniedException.class,
                () -> companyService.getCompanyUsers(company.getId(), requestId));
        assertEquals("You are not authorised to view this company", exception.getMessage());

        verify(companyRepository, times(1)).findById(company.getId());
    }


}

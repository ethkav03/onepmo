package com.example.OnePmo.service;

import com.example.OnePmo.dao.CompanyRepository;
import com.example.OnePmo.dao.DepartmentRepository;
import com.example.OnePmo.dao.UserRepository;
import com.example.OnePmo.database.CustomUserQueries;
import com.example.OnePmo.mapper.CustomModelMapper;
import com.example.OnePmo.model.dto.DepartmentDto;
import com.example.OnePmo.model.entity.Company;
import com.example.OnePmo.model.entity.Department;
import com.example.OnePmo.dataLoaders.TestDataLoader;
import com.example.OnePmo.model.entity.User;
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
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class DepartmentServiceTest {

    @MockBean
    private DepartmentRepository departmentRepository;

    @MockBean
    private CompanyRepository companyRepository;

    @MockBean
    private UserRepository userRepository;

    @Autowired
    private CustomModelMapper mapper;
    @MockBean
    private CustomUserQueries userQueries;

    @Autowired
    private TestDataLoader dataLoader;

    @Autowired
    private DepartmentService departmentService;


    @BeforeEach
    void setUp() {
        dataLoader.loadUsers();
        dataLoader.loadDepartments();
        dataLoader.loadDepartmentCommands();
    }

    @AfterEach
    void tearDown() {
    }

    @Test
    void testGetAllDepartments() {
        Company company = dataLoader.company1;
        company.setMembers(List.of(dataLoader.user1.getId()));

        Long requestId = dataLoader.user1.getId();

        given(companyRepository.findById(company.getId())).willReturn(Optional.of(company));
        given(departmentRepository.findByCompanyId(dataLoader.company1.getId())).willReturn(Optional.of(Arrays.asList(dataLoader.departmentA1)));

        List<DepartmentDto> result = departmentService.getAllDepartments(company.getId(), requestId);

        assertThat(result).hasSize(1).contains(mapper.toDepartmentDto(dataLoader.departmentA1));
        verify(companyRepository, times(1)).findById(company.getId());
        verify(departmentRepository, times(1)).findByCompanyId(dataLoader.company1.getId());
    }

    @Test
    void testGetDepartment() {
        Company company = dataLoader.company1;
        company.setMembers(List.of(dataLoader.user1.getId()));

        Long requestId = dataLoader.user1.getId();

        given(companyRepository.findById(company.getId())).willReturn(Optional.of(company));
        given(departmentRepository.findById(dataLoader.departmentA1.getId())).willReturn(Optional.of(dataLoader.departmentA1));

        DepartmentDto result = departmentService.getDepartment(dataLoader.departmentA1.getId(), company.getId(), requestId);

        assertThat(result).isNotNull().isEqualTo(mapper.toDepartmentDto(dataLoader.departmentA1));
        verify(companyRepository, times(1)).findById(company.getId());
        verify(departmentRepository, times(1)).findById(dataLoader.departmentA1.getId());
    }
    @Test
    void testGetDepartment_NotACompanyMember() {
        Company company = dataLoader.company1;
        company.setMembers(List.of(dataLoader.user1.getId()));

        Long requestId = dataLoader.user3.getId();

        given(companyRepository.findById(company.getId())).willReturn(Optional.of(company));

        AccessDeniedException exception = assertThrows(AccessDeniedException.class,
                () -> departmentService.getDepartment(dataLoader.departmentA1.getId(), company.getId(), requestId));
        assertEquals("You are not authorised to view this department", exception.getMessage());

        verify(companyRepository, times(1)).findById(company.getId());
    }

    @Test
    void testGetDepartment_NotFound() {
        Company company = dataLoader.company1;
        company.setMembers(List.of(dataLoader.user1.getId()));

        Long requestId = dataLoader.user1.getId();

        given(companyRepository.findById(company.getId())).willReturn(Optional.of(company));
        given(departmentRepository.findById(99L)).willReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> departmentService.getDepartment(99L, company.getId(), requestId));

        verify(companyRepository, times(1)).findById(company.getId());
    }

    @Test
    void testCreateDepartment() {
        User user1 = dataLoader.user1;
        user1.setAdmin(true);
        user1.setCompanyId(dataLoader.company1.getId());

        given(companyRepository.findById(dataLoader.company1.getId())).willReturn(Optional.of(dataLoader.company1));
        given(userRepository.findById(user1.getId())).willReturn(Optional.of(user1));

        departmentService.createDepartment(dataLoader.departmentCommand2, dataLoader.company1.getId(), user1.getId());

        verify(companyRepository, times(1)).findById(dataLoader.company1.getId());
        verify(userRepository, times(1)).findById(user1.getId());
        verify(departmentRepository, times(1)).save(any(Department.class));
    }
    @Test
    void testCreateDepartment_NotAdmin() {
        dataLoader.user1.setAdmin(false);
        given(companyRepository.findById(dataLoader.company1.getId())).willReturn(Optional.of(dataLoader.company1));
        given(userRepository.findById(dataLoader.user1.getId())).willReturn(Optional.of(dataLoader.user1));

        AccessDeniedException exception = assertThrows(AccessDeniedException.class,
                () -> departmentService.createDepartment(dataLoader.departmentCommand2, dataLoader.company1.getId(), dataLoader.user1.getId()));
        assertEquals("You are not authorised to create this department.", exception.getMessage());

        verify(companyRepository, times(1)).findById(dataLoader.company1.getId());
        verify(userRepository, times(1)).findById(dataLoader.user1.getId());

    }
    @Test
    void testCreateDepartment_NotMemberOfCompany() {
        given(companyRepository.findById(dataLoader.company1.getId())).willReturn(Optional.of(dataLoader.company1));
        given(userRepository.findById(dataLoader.user2.getId())).willReturn(Optional.of(dataLoader.user2));

        AccessDeniedException exception = assertThrows(AccessDeniedException.class,
                () -> departmentService.createDepartment(dataLoader.departmentCommand2, dataLoader.company1.getId(), dataLoader.user2.getId()));
        assertEquals("You are not authorised to create this department.", exception.getMessage());

        verify(companyRepository, times(1)).findById(dataLoader.company1.getId());
        verify(userRepository, times(1)).findById(dataLoader.user2.getId());

    }


    @Test
    void testCreateDepartment_CompanyNotFound() {
        given(companyRepository.findById(999L)).willReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> departmentService.createDepartment(dataLoader.departmentCommand2, 999L, dataLoader.user1.getId()));
    }

    @Test
    void testUpdateDepartment() {
        dataLoader.user1.setAdmin(true);
        Department department = dataLoader.departmentA1;
        DepartmentDto departmentDto = dataLoader.departmentDtoA1;
        departmentDto.setName(dataLoader.departmentCommand1.getName());
        String oldName = department.getName();
        Long requestId = dataLoader.user1.getId();

        given(departmentRepository.findById(dataLoader.departmentA1.getId())).willReturn(Optional.of(department));
        given(userRepository.findById(dataLoader.user1.getId())).willReturn(Optional.of(dataLoader.user1));
        given(departmentRepository.save(department)).willReturn(department);
        doNothing().when(userQueries).updateDepartment(oldName, department.getName(), dataLoader.company1.getId());

        DepartmentDto result = departmentService.updateDepartment(dataLoader.departmentA1.getId(), dataLoader.company1.getId(), dataLoader.departmentCommand1, requestId);

        assertThat(result).isNotNull().isEqualTo(departmentDto);
        verify(userRepository, times(1)).findById(dataLoader.user1.getId());
        verify(departmentRepository, times(1)).findById(dataLoader.departmentA1.getId());
        verify(departmentRepository, times(1)).save(department);
        verify(userQueries, times(1)).updateDepartment(oldName, department.getName(), dataLoader.company1.getId());
    }

    @Test
    void testUpdateDepartment_NotAdmin() {
        dataLoader.user1.setAdmin(false);
        Department department = dataLoader.departmentA1;
        DepartmentDto departmentDto = dataLoader.departmentDtoA1;
        departmentDto.setName(dataLoader.departmentCommand1.getName());
        Long requestId = dataLoader.user1.getId();

        given(departmentRepository.findById(dataLoader.departmentA1.getId())).willReturn(Optional.of(department));
        given(userRepository.findById(requestId)).willReturn(Optional.of(dataLoader.user1));

        AccessDeniedException exception = assertThrows(AccessDeniedException.class,
                () -> departmentService.updateDepartment(dataLoader.departmentA1.getId(), dataLoader.company1.getId(), dataLoader.departmentCommand1, requestId));
        assertEquals("You are not authorised to update this department.", exception.getMessage());

        verify(userRepository, times(1)).findById(requestId);
        verify(departmentRepository, times(1)).findById(dataLoader.departmentA1.getId());
    }

    @Test
    void testUpdateDepartment_NotMemberOfCompany() {
        Department department = dataLoader.departmentA1;
        DepartmentDto departmentDto = dataLoader.departmentDtoA1;
        departmentDto.setName(dataLoader.departmentCommand1.getName());
        Long requestId = dataLoader.user2.getId();

        given(departmentRepository.findById(dataLoader.departmentA1.getId())).willReturn(Optional.of(department));
        given(userRepository.findById(requestId)).willReturn(Optional.of(dataLoader.user2));

        AccessDeniedException exception = assertThrows(AccessDeniedException.class,
                () -> departmentService.updateDepartment(dataLoader.departmentA1.getId(), dataLoader.company1.getId(), dataLoader.departmentCommand1, requestId));
        assertEquals("You are not authorised to update this department.", exception.getMessage());

        verify(userRepository, times(1)).findById(requestId);
        verify(departmentRepository, times(1)).findById(dataLoader.departmentA1.getId());
    }

    @Test
    void testUpdateDepartment_NotFound() {
        given(departmentRepository.findById(99L)).willReturn(Optional.empty());
        Long requestId = dataLoader.user1.getId();

        assertThrows(EntityNotFoundException.class, () -> departmentService.updateDepartment(99L, dataLoader.company1.getId(), dataLoader.departmentCommand1, requestId));
    }

    @Test
    void testDeleteDepartment() {
        Long requestId = dataLoader.user1.getId();
        dataLoader.user1.setAdmin(true);
        given(departmentRepository.findById(dataLoader.departmentA1.getId())).willReturn(Optional.of(dataLoader.departmentA1));
        given(userRepository.findById(dataLoader.user1.getId())).willReturn(Optional.of(dataLoader.user1));
        doNothing().when(userQueries).removeDepartment(dataLoader.departmentA1.getName(), dataLoader.company1.getId());

        departmentService.deleteDepartment(dataLoader.departmentA1.getId(), dataLoader.company1.getId(), requestId);

        verify(userRepository, times(1)).findById(dataLoader.user1.getId());
        verify(departmentRepository, times(1)).findById(dataLoader.departmentA1.getId());
        verify(departmentRepository, times(1)).delete(dataLoader.departmentA1);
        verify(userQueries, times(1)).removeDepartment(dataLoader.departmentA1.getName(), dataLoader.company1.getId());
    }

    @Test
    void testDeleteDepartment_NotAdmin() {
        dataLoader.user1.setAdmin(false);
        Long requestId = dataLoader.user1.getId();
        given(departmentRepository.findById(dataLoader.departmentA1.getId())).willReturn(Optional.of(dataLoader.departmentA1));
        given(userRepository.findById(requestId)).willReturn(Optional.of(dataLoader.user1));

        AccessDeniedException exception = assertThrows(AccessDeniedException.class,
                () -> departmentService.deleteDepartment(dataLoader.departmentA1.getId(), dataLoader.company1.getId(), requestId));
        assertEquals("You are not authorised to delete this department.", exception.getMessage());

        verify(userRepository, times(1)).findById(requestId);
        verify(departmentRepository, times(1)).findById(dataLoader.departmentA1.getId());
    }
    @Test
    void testDeleteDepartment_NotMemberOfCompany() {
        Long requestId = dataLoader.user2.getId();
        given(departmentRepository.findById(dataLoader.departmentA1.getId())).willReturn(Optional.of(dataLoader.departmentA1));
        given(userRepository.findById(requestId)).willReturn(Optional.of(dataLoader.user2));

        AccessDeniedException exception = assertThrows(AccessDeniedException.class,
                () -> departmentService.deleteDepartment(dataLoader.departmentA1.getId(), dataLoader.company1.getId(), requestId));
        assertEquals("You are not authorised to delete this department.", exception.getMessage());

        verify(userRepository, times(1)).findById(requestId);
        verify(departmentRepository, times(1)).findById(dataLoader.departmentA1.getId());
    }

    @Test
    void testDeleteDepartment_NotFound() {
        given(departmentRepository.findById(99L)).willReturn(Optional.empty());
        Long requestId = dataLoader.user1.getId();

        assertThrows(EntityNotFoundException.class, () -> departmentService.deleteDepartment(99L, dataLoader.company1.getId(), requestId));
    }
}

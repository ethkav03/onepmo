package com.example.OnePmo.service;

import com.example.OnePmo.dao.CompanyRepository;
import com.example.OnePmo.dao.ProjectRepository;
import com.example.OnePmo.dao.UserRepository;
import com.example.OnePmo.exception.ProjectCodeAlreadyExistsException;
import com.example.OnePmo.mapper.CustomModelMapper;
import com.example.OnePmo.model.command.ProjectCommand;
import com.example.OnePmo.model.dto.ProjectDto;
import com.example.OnePmo.model.dto.UserDto;
import com.example.OnePmo.model.entity.Company;
import com.example.OnePmo.model.entity.Project;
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
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class ProjectServiceTest {

    @MockBean
    private ProjectRepository projectRepository;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private CompanyRepository companyRepository;

    @MockBean
    private CustomModelMapper customModelMapper;
    @Autowired
    private CustomModelMapper mapper;

    @Autowired
    private ProjectService projectService;

    @Autowired
    private TestDataLoader dataLoader;

    @BeforeEach
    void setUp() {
        dataLoader.resetProjects();
        dataLoader.loadProjects();
        dataLoader.loadProjectCommands();
        dataLoader.loadUsers();
    }

    @AfterEach
    void tearDown() {
        dataLoader.resetProjects();
    }

    @Test
    void testCreateProject() {
        ProjectCommand command = dataLoader.projectCommand1;
        Long companyId = dataLoader.company1.getId();
        Long createdById = 1L;
        Project project = dataLoader.projectA1;
        project.setProjectApprover(null);

        given(companyRepository.findById(companyId)).willReturn(Optional.of(dataLoader.company1));
        given(projectRepository.save(any(Project.class))).willReturn(project);

        projectService.createProject(command, companyId, createdById);

        verify(companyRepository, times(1)).findById(companyId);
        verify(projectRepository, times(1)).save(any(Project.class));
    }

    @Test
    void testGetProject() {
        User user1 = dataLoader.user1;
        User user2 = dataLoader.user2;

        List<Long> memberIds = List.of(user1.getId(), user2.getId());

        Project project = dataLoader.projectA1;
        project.setMembers(memberIds);

        Long projectId = project.getId();
        Long requestId = user1.getId();

        given(projectRepository.findById(projectId)).willReturn(Optional.of(project));
        given(mapper.toProjectDto(project)).willReturn(ProjectDto.builder()
                .id(projectId)
                .projectName(project.getProjectName())
                .build());

        ProjectDto result = projectService.getProject(projectId, requestId);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(projectId);
        assertThat(result.getProjectName()).isEqualTo("Project A1");

        verify(projectRepository, times(1)).findById(projectId);
    }

    @Test
    void testGetProject_NotFound() {
        Long requestId = dataLoader.user1.getId();

        given(projectRepository.findById(999L)).willReturn(Optional.empty());


        assertThrows(EntityNotFoundException.class, () -> projectService.getProject(999L, requestId));
    }

    @Test
    void testGetAllProjects() {
        User user1 = dataLoader.user1;
        User user2 = dataLoader.user2;

        List<Long> memberIds = List.of(user1.getId(), user2.getId());

        Company company = dataLoader.company1;
        company.setMembers(memberIds);

        Project project1 = dataLoader.projectA1;
        Project project2 = dataLoader.projectA2;
        Long requestId = user1.getId();

        given(companyRepository.findById(company.getId())).willReturn(Optional.of(company));
        given(projectRepository.findByCompanyId(company.getId())).willReturn(Optional.of(Arrays.asList(project1, project2)));


        List<ProjectDto> result = projectService.getAllProjects(company.getId(), requestId);


        assertThat(result).hasSize(2);
        verify(companyRepository, times(1)).findById(company.getId());
        verify(projectRepository, times(1)).findByCompanyId(company.getId());
    }

    @Test
    void testGetAllProjects_NotProjectMember() {
        User user1 = dataLoader.user1;
        User user2 = dataLoader.user2;
        User user3 = dataLoader.user3;

        List<Long> memberIds = List.of(user1.getId(), user2.getId());

        Company company = dataLoader.company1;
        company.setMembers(memberIds);

        Long requestId = user3.getId();

        given(companyRepository.findById(company.getId())).willReturn(Optional.of(company));


        AccessDeniedException exception = assertThrows(AccessDeniedException.class,
                () -> projectService.getAllProjects(company.getId(), requestId));
        assertEquals("You are not authorised to view this companies projects", exception.getMessage());


        verify(companyRepository, times(1)).findById(company.getId());
    }

    @Test
    void testUpdateProject() {
        Long projectId = dataLoader.projectA1.getId();
        Long requestId = dataLoader.user1.getId();
        dataLoader.projectA1.setProjectLead(requestId);
        ProjectCommand command = dataLoader.projectCommand1;
        Project updatedProject = dataLoader.projectA1;
        updatedProject.setProjectName(command.getProjectName());
        updatedProject.setDescription(command.getDescription());

        given(projectRepository.findById(projectId)).willReturn(Optional.of(dataLoader.projectA1));
        given(userRepository.findById(requestId)).willReturn(Optional.of(dataLoader.user1));
        given(projectRepository.save(dataLoader.projectA1)).willReturn(updatedProject);

        Project result = projectService.updateProject(projectId, dataLoader.company1.getId(), command, requestId);

        assertThat(result).isNotNull().isEqualTo(updatedProject);
        verify(projectRepository, times(1)).findById(projectId);
        verify(userRepository, times(1)).findById(requestId);
        verify(projectRepository, times(1)).save(dataLoader.projectA1);
    }

    @Test
    void testUpdateProject_NonMemberAdmin() {
        Long projectId = dataLoader.projectA1.getId();
        Long requestId = dataLoader.user1.getId();
        Long companyId = dataLoader.company1.getId();
        User user1 = dataLoader.user1;
        user1.setAdmin(true);
        user1.setCompanyId(companyId);
        dataLoader.projectA1.setProjectLead(dataLoader.user2.getId());
        dataLoader.projectA1.setCompany(dataLoader.company1);
        ProjectCommand command = dataLoader.projectCommand1;
        Project updatedProject = dataLoader.projectA1;
        updatedProject.setProjectName(command.getProjectName());
        updatedProject.setDescription(command.getDescription());

        given(projectRepository.findById(projectId)).willReturn(Optional.of(dataLoader.projectA1));
        given(userRepository.findById(requestId)).willReturn(Optional.of(dataLoader.user1));
        given(projectRepository.save(dataLoader.projectA1)).willReturn(updatedProject);

        Project result = projectService.updateProject(projectId, companyId, command, requestId);

        assertThat(result).isNotNull().isEqualTo(updatedProject);
        verify(projectRepository, times(1)).findById(projectId);
        verify(userRepository, times(1)).findById(requestId);
        verify(projectRepository, times(1)).save(dataLoader.projectA1);
    }

    @Test
    void testUpdateProject_NotProjectLead() {
        Long projectId = dataLoader.projectA1.getId();
        Long requestId = dataLoader.user1.getId();
        User user1 = dataLoader.user1;
        user1.setAdmin(false);
        dataLoader.projectA1.setProjectLead(dataLoader.user2.getId());
        ProjectCommand command = dataLoader.projectCommand1;

        given(projectRepository.findById(projectId)).willReturn(Optional.of(dataLoader.projectA1));
        given(userRepository.findById(requestId)).willReturn(Optional.of(user1));

        AccessDeniedException exception = assertThrows(AccessDeniedException.class,
                () -> projectService.updateProject(projectId, dataLoader.company1.getId(), command, requestId));
        assertEquals("You are not authorised to update this project.", exception.getMessage());

        verify(projectRepository, times(1)).findById(projectId);
        verify(userRepository, times(1)).findById(requestId);
    }

    @Test
    void testDeleteProject() {
        dataLoader.projectA1.setProjectLead(dataLoader.user1.getId());
        Long projectId = dataLoader.projectA1.getId();
        Long requestId = dataLoader.user1.getId();
        dataLoader.user1.setAdmin(false);
        dataLoader.user1.setCompanyId(dataLoader.company1.getId());

        given(projectRepository.findById(projectId)).willReturn(Optional.of(dataLoader.projectA1));
        given(userRepository.findById(requestId)).willReturn(Optional.of(dataLoader.user1));


        projectService.deleteProject(dataLoader.projectA1.getId(), dataLoader.company1.getId(), requestId);

        dataLoader.projectA1.setProjectLead(dataLoader.user3.getId());
        dataLoader.user1.setAdmin(true);

        given(projectRepository.findById(projectId)).willReturn(Optional.of(dataLoader.projectA1));
        given(userRepository.findById(requestId)).willReturn(Optional.of(dataLoader.user1));


        projectService.deleteProject(dataLoader.projectA1.getId(), dataLoader.company1.getId(), requestId);


        verify(projectRepository, times(2)).findById(projectId);
        verify(userRepository, times(2)).findById(requestId);
        verify(projectRepository, times(2)).deleteById(projectId);
    }

    @Test
    void testDeleteProject_NotProjectLead() {
        dataLoader.user1.setAdmin(false);
        dataLoader.projectA1.setProjectLead(dataLoader.user2.getId());
        Long projectId = dataLoader.projectA1.getId();
        Long requestId = dataLoader.user1.getId();

        given(projectRepository.findById(projectId)).willReturn(Optional.of(dataLoader.projectA1));
        given(userRepository.findById(requestId)).willReturn(Optional.of(dataLoader.user1));

        AccessDeniedException exception = assertThrows(AccessDeniedException.class,
                () -> projectService.deleteProject(dataLoader.projectA1.getId(), dataLoader.company1.getId(), requestId));
        assertEquals("You are not authorised to delete this project.", exception.getMessage());


        verify(projectRepository, times(1)).findById(projectId);
        verify(userRepository, times(1)).findById(requestId);
    }

    @Test
    void testDeleteProject_NotAdmin() {
        dataLoader.projectA1.setProjectLead(dataLoader.user2.getId());
        dataLoader.user1.setAdmin(false);
        Long projectId = dataLoader.projectA1.getId();
        Long requestId = dataLoader.user1.getId();

        given(projectRepository.findById(projectId)).willReturn(Optional.of(dataLoader.projectA1));
        given(userRepository.findById(requestId)).willReturn(Optional.of(dataLoader.user1));

        AccessDeniedException exception = assertThrows(AccessDeniedException.class,
                () -> projectService.deleteProject(dataLoader.projectA1.getId(), dataLoader.company1.getId(), requestId));
        assertEquals("You are not authorised to delete this project.", exception.getMessage());


        verify(projectRepository, times(1)).findById(projectId);
        verify(userRepository, times(1)).findById(requestId);
    }

    @Test
    void testDeleteProject_NotFound() {

        Long projectId = dataLoader.projectA1.getId();
        Long requestId = dataLoader.user1.getId();

        given(projectRepository.findById(projectId)).willReturn(Optional.of(dataLoader.projectA1));


        assertThrows(EntityNotFoundException.class, () -> projectService.deleteProject(dataLoader.projectA1.getId(), dataLoader.company1.getId(), requestId));
    }

    @Test
    void testGetProjectUsers_NotProjectMember() {
        User user1 = dataLoader.user1;
        User user2 = dataLoader.user2;
        User user3 = dataLoader.user3;

        List<Long> memberIds = List.of(user1.getId(), user2.getId());

        Project project = dataLoader.projectA1;
        project.setMembers(memberIds);

        Long requestId = user3.getId();


        given(projectRepository.findById(project.getId())).willReturn(Optional.of(project));

        AccessDeniedException exception = assertThrows(AccessDeniedException.class,
                () -> projectService.getProjectUsers(project.getId(), requestId));
        assertEquals("You are not authorised to view this projects users", exception.getMessage());

        verify(projectRepository, times(1)).findById(project.getId());
    }

    @Test
    void testGetProjectUsers() {
        User user1 = dataLoader.user1;
        User user2 = dataLoader.user2;

        List<Long> memberIds = List.of(user1.getId(), user2.getId());

        Project project = dataLoader.projectA1;
        project.setMembers(memberIds);

        List<User> users = List.of(user1, user2);

        UserDto userDto1 = dataLoader.userDto1;
        UserDto userDto2 = dataLoader.userDto2;
        List<UserDto> userDtos = List.of(userDto1, userDto2);
        Long requestId = user1.getId();


        given(projectRepository.findById(project.getId())).willReturn(Optional.of(project));
        given(userRepository.findAllById(memberIds)).willReturn(users);
        given(customModelMapper.toUserDtoList(users)).willReturn(userDtos);


        List<UserDto> result = projectService.getProjectUsers(project.getId(), requestId);

        verify(projectRepository, times(1)).findById(project.getId());
        verify(userRepository, times(1)).findAllById(memberIds);
        verify(customModelMapper, times(1)).toUserDtoList(users);

        assertEquals(2, result.size());
        assertEquals(userDtos, result);
    }
    @Test
    void testCreateProject_DuplicateProjectCode() {
        ProjectCommand command = dataLoader.projectCommand1;
        Long companyId = dataLoader.company1.getId();
        Long createdById = 1L;

        given(companyRepository.findById(companyId)).willReturn(Optional.of(dataLoader.company1));
        given(projectRepository.existsByProjectCodeAndCompany(command.getProjectCode(), dataLoader.company1))
                .willReturn(true);

        ProjectCodeAlreadyExistsException exception = assertThrows(ProjectCodeAlreadyExistsException.class, () ->
                projectService.createProject(command, companyId, createdById)
        );

        assertEquals("Project code '" + command.getProjectCode() + "' already exists for this company.", exception.getMessage());

        verify(projectRepository, times(1))
                .existsByProjectCodeAndCompany(command.getProjectCode(), dataLoader.company1);

        verify(projectRepository, times(0)).save(any(Project.class));
    }
}

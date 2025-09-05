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
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ProjectService {

    @Autowired
    private  ProjectRepository projectRepository;
    @Autowired
    private  CompanyRepository companyRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private  CustomModelMapper mapper;

    @Caching(evict = {
            @CacheEvict(value = "projects", key = "#companyId"),
    })
    public void createProject(ProjectCommand projectCommand, Long companyId, Long requestId) {
        if (projectCommand.getProjectName() == null || projectCommand.getProjectName().isBlank()) {
            throw new IllegalArgumentException("Project name must not be blank");
        }

        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new EntityNotFoundException("Company with ID " + companyId + " not found"));

        if (projectRepository.existsByProjectCodeAndCompany(projectCommand.getProjectCode(), company)) {
            throw new ProjectCodeAlreadyExistsException(projectCommand.getProjectCode());
        }
        Project project = new Project(
                projectCommand.getProjectName(),
                projectCommand.getProjectCode(),
                projectCommand.getProjectLead(),
                company,
                projectCommand.getProjectApprover(),
                LocalDate.now(),
                requestId
        );

        project.setDescription(projectCommand.getDescription());
        project.setDue(projectCommand.getDue());

        Set<Long> members = new HashSet<>(Optional.ofNullable(projectCommand.getMembers()).orElse(Collections.emptyList()));
        members.add(requestId);
        Optional.ofNullable(projectCommand.getProjectLead()).ifPresent(members::add);
        Optional.ofNullable(projectCommand.getProjectApprover()).ifPresent(members::add);

        project.setMembers(new ArrayList<>(members));
       projectRepository.save(project);
    }

    @Cacheable(value = "project", key = "#id")
    public ProjectDto getProject(Long id, Long requestId) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Project with ID " + id + " not found"));

        if (!project.getMembers().contains(requestId)) {
            throw  new AccessDeniedException("You are not authorised to view this project");
        }

        return mapper.toProjectDto(project);
    }

    @Cacheable(value = "projects", key = "#companyId")
    public List<ProjectDto> getAllProjects(Long companyId, Long requestId) {
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new EntityNotFoundException("Company with ID " + companyId + " not found"));

        if (!company.getMembers().contains(requestId)) {
            throw  new AccessDeniedException("You are not authorised to view this companies projects");
        }

        return projectRepository.findByCompanyId(companyId)
                .orElseThrow(() -> new EntityNotFoundException("No projects found for Company ID: " + companyId))
                .stream()
                .map(mapper::toProjectDto)
                .collect(Collectors.toList());
    }

    @Cacheable(value = "project-users", key = "#id")
    public List<UserDto> getProjectUsers(Long id, Long requestId) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Project with ID " + id + " not found"));

        if (!project.getMembers().contains(requestId)) {
            throw  new AccessDeniedException("You are not authorised to view this projects users");
        }

        List<User> users = userRepository.findAllById(project.getMembers());
        return mapper.toUserDtoList(users);
    }

    @Caching(evict = {
            @CacheEvict(value = "projects", key = "#companyId"),
            @CacheEvict(value = "project", key = "#id"),
            @CacheEvict(value = "project-users", key = "#id")
    })
    public Project updateProject(Long id, Long companyId, ProjectCommand projectCommand, Long requestId) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Project with ID " + id + " not found"));

        User requestUser = userRepository.findById(requestId)
                .orElseThrow(() -> new EntityNotFoundException("User with ID " + requestId + " not found"));

        if (!(project.getProjectLead().equals(requestId) ||
                (requestUser.isAdmin() && requestUser.getCompanyId().equals(companyId) && project.getCompany().getId().equals(companyId)))) {
            throw new AccessDeniedException("You are not authorised to update this project.");
        }
        project.setProjectName(projectCommand.getProjectName());
        project.setProjectCode(projectCommand.getProjectCode());
        project.setProjectLead(projectCommand.getProjectLead());
        project.setProjectApprover(projectCommand.getProjectApprover());
        project.setDescription(projectCommand.getDescription());
        project.setDue(projectCommand.getDue());

        Set<Long> members = new HashSet<>(Optional.ofNullable(projectCommand.getMembers()).orElse(Collections.emptyList()));
        Optional.ofNullable(projectCommand.getProjectLead()).ifPresent(members::add);
        Optional.ofNullable(projectCommand.getProjectApprover()).ifPresent(members::add);
        project.setMembers(new ArrayList<>(members));

        return projectRepository.save(project);
    }

    @Caching(evict = {
            @CacheEvict(value = "projects", key = "#companyId"),
            @CacheEvict(value = "project", key = "#id"),
            @CacheEvict(value = "project-users", key = "#id"),
            @CacheEvict(value = "tasks", key = "#id"),
            @CacheEvict(value = "task", allEntries = true)
    })
    public void deleteProject(Long id, Long companyId, Long requestId) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Project with ID " + id + " not found"));

        User requestUser = userRepository.findById(requestId)
                .orElseThrow(() -> new EntityNotFoundException("User with ID " + requestId + " not found"));

        if (!project.getProjectLead().equals(requestId) && !(requestUser.isAdmin() && requestUser.getCompanyId().equals(companyId))) {
            throw new AccessDeniedException("You are not authorised to delete this project.");
        }

        projectRepository.deleteById(id);
    }
}
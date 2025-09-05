package com.example.OnePmo.controller;

import com.example.OnePmo.model.command.ProjectCommand;
import com.example.OnePmo.model.dto.ProjectDto;
import com.example.OnePmo.model.dto.UserDto;
import com.example.OnePmo.model.entity.Project;
import com.example.OnePmo.service.CustomOAuth2UserService;
import com.example.OnePmo.service.ProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ProjectController {
    @Autowired
    private CustomOAuth2UserService customOAuth2UserService;


    private final ProjectService projectService;

    @GetMapping("/{companyId}/projects")
    public List<ProjectDto> getAllProjects(Authentication authentication, @PathVariable Long companyId) {
        Long createdById = customOAuth2UserService.getAuthenticatedUserId(authentication);
        return projectService.getAllProjects(companyId, createdById);
    }

    @GetMapping("/{companyId}/projects/{id}")
    public ProjectDto getProject(Authentication authentication, @PathVariable Long id) {
        Long createdById = customOAuth2UserService.getAuthenticatedUserId(authentication);
        return projectService.getProject(id, createdById);
    }

    @GetMapping("/{companyId}/projects/{id}/users")
    public List<UserDto> getProjectUsers(Authentication authentication, @PathVariable("id") Long id) {
        Long createdById = customOAuth2UserService.getAuthenticatedUserId(authentication);
        return projectService.getProjectUsers(id, createdById);
    }

    @PostMapping("/{companyId}/projects")
    public void createProject(Authentication authentication, @PathVariable Long companyId, @RequestBody ProjectCommand projectCommand) {
        Long createdById = customOAuth2UserService.getAuthenticatedUserId(authentication);
        projectService.createProject(projectCommand, companyId, createdById);
    }

    @PutMapping("/{companyId}/projects/{id}")
    public Project updateProject(Authentication authentication, @PathVariable Long id, @PathVariable Long companyId, @RequestBody ProjectCommand projectCommand) {
        Long createdById = customOAuth2UserService.getAuthenticatedUserId(authentication);
        return projectService.updateProject(id, companyId, projectCommand, createdById);
    }

    @DeleteMapping("/{companyId}/projects/{id}")
    public void deleteProject(Authentication authentication, @PathVariable Long id, @PathVariable Long companyId) {
        Long createdById = customOAuth2UserService.getAuthenticatedUserId(authentication);
        projectService.deleteProject(id, companyId, createdById);
    }
}
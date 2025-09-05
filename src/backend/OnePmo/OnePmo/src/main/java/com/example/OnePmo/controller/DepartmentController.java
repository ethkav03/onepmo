package com.example.OnePmo.controller;

import com.example.OnePmo.model.command.DepartmentCommand;
import com.example.OnePmo.model.dto.DepartmentDto;
import com.example.OnePmo.model.entity.Department;
import com.example.OnePmo.service.CustomOAuth2UserService;
import com.example.OnePmo.service.DepartmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class DepartmentController {

    @Autowired
    private DepartmentService departmentService;

    @Autowired
    private CustomOAuth2UserService customOAuth2UserService;

    @GetMapping("/{companyId}/departments")
    public List<DepartmentDto> getAllDepartments(Authentication authentication, @PathVariable Long companyId) {
        Long requestId = customOAuth2UserService.getAuthenticatedUserId(authentication);
        return departmentService.getAllDepartments(companyId, requestId);
    }

    @GetMapping("/{companyId}/departments/{id}")
    public DepartmentDto getDepartment(Authentication authentication, @PathVariable Long companyId, @PathVariable Long id) {
        Long requestId = customOAuth2UserService.getAuthenticatedUserId(authentication);
        return departmentService.getDepartment(id, companyId, requestId);
    }

    @PostMapping("/{companyId}/departments")
    public void createDepartment(Authentication authentication, @PathVariable Long companyId, @RequestBody DepartmentCommand departmentCommand) {
        Long requestId = customOAuth2UserService.getAuthenticatedUserId(authentication);
        departmentService.createDepartment(departmentCommand, companyId, requestId);
    }

    @PutMapping("/{companyId}/departments/{id}")
    public DepartmentDto updateDepartment(Authentication authentication, @PathVariable Long id, @PathVariable Long companyId, @RequestBody DepartmentCommand departmentCommand) {
        Long requestId = customOAuth2UserService.getAuthenticatedUserId(authentication);
        return departmentService.updateDepartment(id, companyId, departmentCommand, requestId);
    }

    @DeleteMapping("/{companyId}/departments/{id}")
    public void deleteDepartment(Authentication authentication, @PathVariable Long id, @PathVariable Long companyId) {
        Long requestId = customOAuth2UserService.getAuthenticatedUserId(authentication);
        departmentService.deleteDepartment(id, companyId, requestId);
    }
}

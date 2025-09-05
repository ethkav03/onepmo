package com.example.OnePmo.controller;

import com.example.OnePmo.model.command.CompanyCommand;
import com.example.OnePmo.model.dto.AdminRequest;
import com.example.OnePmo.model.dto.CompanyDto;
import com.example.OnePmo.model.dto.UserDto;
import com.example.OnePmo.model.entity.Company;
import com.example.OnePmo.service.CompanyService;
import com.example.OnePmo.service.CustomOAuth2UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class CompanyController {

    @Autowired
    private CompanyService companyService;
    @Autowired
    private CustomOAuth2UserService customOAuth2UserService;

    @GetMapping("/company")
    public List<CompanyDto> getCompanies() {
        return companyService.getCompanies();
    }

    @GetMapping("/company/{id}")
    public CompanyDto getCompany(Authentication authentication, @PathVariable("id") Long id) {
        Long requestId = customOAuth2UserService.getAuthenticatedUserId(authentication);
        return companyService.getCompany(id, requestId);
    }

    @GetMapping("/company/{id}/users")
    public List<UserDto> getCompanyUsers(Authentication authentication, @PathVariable("id") Long id) {
        Long requestId = customOAuth2UserService.getAuthenticatedUserId(authentication);
        return companyService.getCompanyUsers(id, requestId);
    }

    @PostMapping("/company")
    public void addCompany(Authentication authentication, @RequestBody CompanyCommand companyCommand) {
        Long requestId = customOAuth2UserService.getAuthenticatedUserId(authentication);
        companyService.addCompany(companyCommand, requestId);
    }

    @DeleteMapping("/company/{id}")
    public void deleteCompany(Authentication authentication, @PathVariable("id") Long id) {
        Long requestId = customOAuth2UserService.getAuthenticatedUserId(authentication);
        companyService.deleteCompany(id, requestId);
    }

    @PutMapping("/company/{id}")
    public Company updateCompany(Authentication authentication, @PathVariable("id") Long id, @RequestBody CompanyCommand companyCommand) {
        Long requestId = customOAuth2UserService.getAuthenticatedUserId(authentication);
        return companyService.updateCompany(id, companyCommand, requestId);
    }

    @PutMapping("/company/{id}/members")
    public Company updateMembers(Authentication authentication, @PathVariable("id") Long id, @RequestBody List<Long> members) {
        Long requestId = customOAuth2UserService.getAuthenticatedUserId(authentication);
        return companyService.updateMembers(id, members, requestId);
    }
    @PutMapping("/company/{id}/admin")
    public void setAdmin(Authentication authentication, @PathVariable("id") Long id, @RequestBody AdminRequest adminRequest) {
        Long requestId = customOAuth2UserService.getAuthenticatedUserId(authentication);
        companyService.setAdmin(id, adminRequest, requestId);
    }

}

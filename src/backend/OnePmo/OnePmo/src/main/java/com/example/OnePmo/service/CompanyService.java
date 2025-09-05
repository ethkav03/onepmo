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
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CompanyService {

    @Autowired
    private  CompanyRepository companyRepository;

    @Autowired
    private CustomUserQueries customUserQueries;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private  CustomModelMapper mapper;

    public List<CompanyDto> getCompanies() { // TMP will not be part of final product
        List<Company> companies = companyRepository.findAll();
        return companies.stream()
                .map(mapper::toCompanyDto)
                .collect(Collectors.toList());
    }

    @Cacheable(value = "company", key = "#id")
    public CompanyDto getCompany(Long id, Long requestId) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Company with ID " + id + " not found"));

        if (!company.getMembers().contains(requestId)){
            throw new AccessDeniedException("You are not authorised to view this company");
        }
        return mapper.toCompanyDto(company);
    }
    @Cacheable(value = "company-users", key = "#id")
    public List<UserDto> getCompanyUsers(Long id, Long requestId) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Company with ID " + id + " not found"));

        if (!company.getMembers().contains(requestId)){
            throw new AccessDeniedException("You are not authorised to view this company");
        }

        List<User> users = userRepository.findAllById(company.getMembers());
        return mapper.toUserDtoList(users);
    }



   public void addCompany(CompanyCommand companyCommand, Long ownerId) {
       if (companyCommand.getName() == null || companyCommand.getName().isBlank()) {
           throw new IllegalArgumentException("Company name must not be null or blank");
       }
        Company company = new Company(companyCommand.getName(), ownerId);
        company.addMember(ownerId);
        company = companyRepository.save(company);
        // set the users company and admin status
        User user = userRepository.findById(ownerId)
                .orElseThrow(() -> new EntityNotFoundException("User with ID " + ownerId + " not found"));
        user.setCompanyId(company.getId());
        user.setAdmin(true);
        userRepository.save(user);
    }

    @Caching(evict = {
            @CacheEvict(value = "company", key = "#id"),
    })
    public Company updateCompany(Long id, CompanyCommand companyCommand, Long ownerId) {
        Company currentCompany = companyRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Company with ID " + id + " not found"));

        if (!currentCompany.getOwnerId().equals(ownerId)) {
            throw new AccessDeniedException("You are not authorised to update this company.");
        }

        Company updatedCompany = mapper.toCompany(companyCommand);
        currentCompany.setName(updatedCompany.getName());

       companyRepository.save(currentCompany);
       return currentCompany;
    }

    @Caching(evict = {
            @CacheEvict(value = "company", key = "#id"),
            @CacheEvict(value = "company-users", key = "#id"),
            @CacheEvict(value = "projects", key = "#id"),
            @CacheEvict(value = "project", allEntries = true),
            @CacheEvict(value = "project-users", allEntries = true)
    })
    public Company updateMembers(Long id, List<Long> members, Long ownerId) {
        Company currentCompany = companyRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Company with ID " + id + " not found"));
        Set<Long> currentCompanyMembers = new HashSet<>(currentCompany.getMembers());
        Set<Long> newMembersSet = new HashSet<>(members);



        User requestUser = userRepository.findById(ownerId)
                .orElseThrow(() -> new EntityNotFoundException("User with ID " + ownerId + " not found"));

        if (!(requestUser.isAdmin() && requestUser.getCompanyId().equals(id))) {
            throw new AccessDeniedException("You are not authorised to update this companies members.");
        }
        if (!newMembersSet.contains(currentCompany.getOwnerId())) {
            throw new IllegalArgumentException("You cannot remove the company owner");
        }

        if (!newMembersSet.equals(currentCompanyMembers)) {
            List<Long> newMembers = newMembersSet.stream()
                    .filter(memberId -> !currentCompanyMembers.contains(memberId))
                    .collect(Collectors.toList());

            List<Long> removedMembers = currentCompanyMembers.stream()
                    .filter(currentMemberId -> !newMembersSet.contains(currentMemberId))
                    .collect(Collectors.toList());

            if (!newMembers.isEmpty()) {
                customUserQueries.addCompanyToUsers(newMembers, currentCompany.getId());
            }
            if (!removedMembers.isEmpty()) {
                customUserQueries.removeCompanyFromUsers(removedMembers);
                projectRepository.nullifyProjectLeads(id, removedMembers);
                projectRepository.nullifyProjectApprovers(id, removedMembers);
                projectRepository.removeMembersFromProjects(id, removedMembers);

            }

            currentCompany.setMembers(members);

            return companyRepository.save(currentCompany);
        }

        return currentCompany;
    }

    @Caching(evict = {
            @CacheEvict(value = "company", key = "#id"),
            @CacheEvict(value = "company-users", key = "#id"),
            @CacheEvict(value = "projects", allEntries = true),
            @CacheEvict(value = "project", allEntries = true),
            @CacheEvict(value = "project-users", allEntries = true),
            @CacheEvict(value = "departments", allEntries = true),
            @CacheEvict(value = "department", allEntries = true),
            @CacheEvict(value = "tasks", allEntries = true),
            @CacheEvict(value = "task", allEntries = true),
    })
    public void deleteCompany(Long id, Long ownerId) {
        Company currentCompany = companyRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Company with ID " + id + " not found"));

        if (!currentCompany.getOwnerId().equals(ownerId)) {
            throw new AccessDeniedException("You are not authorised to delete this company.");
        }

        companyRepository.deleteById(id);
    }

    @Caching(evict = {
            @CacheEvict(value = "company-users", key = "#id")
    })
    public void setAdmin(Long id, AdminRequest adminRequest, Long ownerId) {

        User requestUser = userRepository.findById(ownerId)
                .orElseThrow(() -> new EntityNotFoundException("User with ID " + ownerId + " not found"));

        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Company with ID " + id + " not found"));

        if (!(requestUser.isAdmin() && requestUser.getCompanyId().equals(id))) {
            throw new AccessDeniedException("You are not authorised to update this companies members.");
        }

        if (company.getOwnerId().equals(adminRequest.getUserId())) {
            throw new IllegalArgumentException("You cannot edit the company owner");
        }

        User userToEdit = userRepository.findById(adminRequest.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("User with ID " + adminRequest.getUserId() + " not found"));

        if (!(userToEdit.getCompanyId().equals(requestUser.getCompanyId()))) {
            throw new AccessDeniedException("User is not part of the company");
        }

        userToEdit.setAdmin(adminRequest.getBool());
        userRepository.save(userToEdit);
    }
}

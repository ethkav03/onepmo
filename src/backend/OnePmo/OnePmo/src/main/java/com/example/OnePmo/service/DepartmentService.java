package com.example.OnePmo.service;

import com.example.OnePmo.dao.CompanyRepository;
import com.example.OnePmo.dao.DepartmentRepository;
import com.example.OnePmo.dao.UserRepository;
import com.example.OnePmo.database.CustomUserQueries;
import com.example.OnePmo.mapper.CustomModelMapper;
import com.example.OnePmo.model.command.DepartmentCommand;
import com.example.OnePmo.model.dto.DepartmentDto;
import com.example.OnePmo.model.entity.Company;
import com.example.OnePmo.model.entity.Department;
import com.example.OnePmo.model.entity.User;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DepartmentService {

    @Autowired
    private  DepartmentRepository departmentRepository;
    @Autowired
    private  CompanyRepository companyRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private  CustomModelMapper mapper;
    @Autowired
    private CustomUserQueries customUserQueries;

    @Cacheable(value = "departments", key = "#companyId")
    public List<DepartmentDto> getAllDepartments(Long companyId, Long requestId) {
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new EntityNotFoundException("Company with ID " + companyId + " not found"));

        if (!company.getMembers().contains(requestId)) {
            throw new AccessDeniedException("You are not authorised to view these departments");
        }

        return departmentRepository.findByCompanyId(companyId)
                .orElseThrow(() -> new EntityNotFoundException("No departments found for Company ID: " + companyId))
                .stream()
                .map(mapper::toDepartmentDto)
                .collect(Collectors.toList());
    }

    @Cacheable(value = "department", key = "#id")
    public DepartmentDto getDepartment(Long id, Long companyId, Long requestId) {
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new EntityNotFoundException("Company with ID " + companyId + " not found"));
        if (!company.getMembers().contains(requestId)) {
            throw new AccessDeniedException("You are not authorised to view this department");
        }

        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Department with ID " + id + " not found"));
        return mapper.toDepartmentDto(department);
    }

    @Caching(evict = {
            @CacheEvict(value = "departments", key = "#companyId"),
            @CacheEvict(value = "company", key = "#companyId"),
    })
    public void createDepartment(DepartmentCommand departmentCommand, Long companyId, Long requestId) {
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new EntityNotFoundException("Company with ID " + companyId + " not found"));

        User requestUser = userRepository.findById(requestId)
                .orElseThrow(() -> new EntityNotFoundException("User with ID " + requestId + " not found"));

        if (!(requestUser.isAdmin() && requestUser.getCompanyId().equals(companyId))) {
            throw new AccessDeniedException("You are not authorised to create this department.");
        }

        Department department = new Department();
        department.setName(departmentCommand.getName());
        department.setCompany(company);

        departmentRepository.save(department);

    }

    @Caching(evict = {
            @CacheEvict(value = "departments", key = "#companyId"),
            @CacheEvict(value = "department", key = "#id"),
            @CacheEvict(value = "company", key = "#companyId"),
            @CacheEvict(value = "company-users", key = "#companyId")
    })
    public DepartmentDto updateDepartment(Long id, Long companyId, DepartmentCommand departmentCommand, Long requestId) {
        Department currentDepartment = departmentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Department with ID " + id + " not found"));

        User requestUser = userRepository.findById(requestId)
                .orElseThrow(() -> new EntityNotFoundException("User with ID " + requestId + " not found"));

        if (!requestUser.isAdmin() || !requestUser.getCompanyId().equals(companyId)) {
            throw new AccessDeniedException("You are not authorised to update this department.");
        }

        customUserQueries.updateDepartment(currentDepartment.getName(), departmentCommand.getName(), companyId);

        currentDepartment.setName(departmentCommand.getName());

        Department updatedDepartment = departmentRepository.save(currentDepartment);
        return mapper.toDepartmentDto(updatedDepartment);
    }

    @Caching(evict = {
            @CacheEvict(value = "department", key = "#id"),
            @CacheEvict(value = "departments", key = "#companyId"),
            @CacheEvict(value = "company", key = "#companyId"),
            @CacheEvict(value = "company-users", key = "#companyId")
    })
    public void deleteDepartment(Long id, Long companyId, Long requestId) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Department with ID " + id + " not found"));

        User requestUser = userRepository.findById(requestId)
                .orElseThrow(() -> new EntityNotFoundException("User with ID " + requestId + " not found"));

        if (!(requestUser.isAdmin() && requestUser.getCompanyId().equals(companyId))) {
            throw new AccessDeniedException("You are not authorised to delete this department.");
        }

        customUserQueries.removeDepartment(department.getName(), companyId);
        departmentRepository.delete(department);
    }
}


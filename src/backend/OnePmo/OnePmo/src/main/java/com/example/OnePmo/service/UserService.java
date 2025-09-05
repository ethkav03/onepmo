package com.example.OnePmo.service;

import com.example.OnePmo.dao.UserRepository;
import com.example.OnePmo.mapper.CustomModelMapper;
import com.example.OnePmo.model.dto.UserDto;
import com.example.OnePmo.model.entity.User;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import java.nio.file.AccessDeniedException;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CustomModelMapper mapper;

    public List<UserDto> searchUsersByEmail(String query) {
        List<User> users = userRepository.findByEmailContainingIgnoreCase(query);
        return users.stream().map(mapper::toUserDto).collect(Collectors.toList());
    }


    public UserDto findByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException("User with email " + email + " not found"));
        return mapper.toUserDto(user);
    }
    public UserDto findById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User with email " + id + " not found"));
        return mapper.toUserDto(user);
    }

    @Caching(evict = {
            @CacheEvict(value = "project-users", allEntries = true),
            @CacheEvict(value = "company-users", allEntries = true)
    })
    public UserDto updateDepartments(Long id, List<String> departments, Long createdbyId) throws AccessDeniedException {
        User requestUser = userRepository.findById(createdbyId)
                .orElseThrow(() -> new EntityNotFoundException("User with email " + createdbyId + " not found"));

        if (!requestUser.isAdmin()) {
            throw new AccessDeniedException("You are not authorised to edit this user");
        }

        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User with email " + id + " not found"));

        if (!requestUser.getCompanyId().equals(user.getCompanyId())){
            throw new AccessDeniedException("You are not part of the same company");
        }
        user.setDepartmentNames(departments);
        User updatedUser = userRepository.save(user);

        return mapper.toUserDto(updatedUser);
    }
}


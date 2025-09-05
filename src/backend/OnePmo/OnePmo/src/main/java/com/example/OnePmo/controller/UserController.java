package com.example.OnePmo.controller;

import com.example.OnePmo.model.dto.UserDto;
import com.example.OnePmo.model.entity.User;
import com.example.OnePmo.service.CustomOAuth2UserService;
import com.example.OnePmo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.file.AccessDeniedException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private CustomOAuth2UserService auth2UserService;
    @GetMapping("/users/search")
    public List<UserDto> searchUsersByEmail(@RequestParam String query) {
        return userService.searchUsersByEmail(query);
    }

    @GetMapping("/users/email/{email}")
    public UserDto getUserByEmail(@PathVariable String email) {
        return userService.findByEmail(email);
    }
    @GetMapping("/users/id/{id}")
    public UserDto getUserById(@PathVariable Long id) {
        return userService.findById(id);
    }

    @GetMapping("/users/me")
    public User getUserEmail(Authentication authentication) {
        return auth2UserService.getAuthenticatedUser(authentication);
    }

    @PutMapping("/users/{id}/department")
    public UserDto UpdateDepartments (Authentication authentication, @PathVariable Long id, @RequestBody List<String> departments) throws AccessDeniedException {
        Long createdById = auth2UserService.getAuthenticatedUserId(authentication);
        return userService.updateDepartments(id,departments, createdById);
    }
}

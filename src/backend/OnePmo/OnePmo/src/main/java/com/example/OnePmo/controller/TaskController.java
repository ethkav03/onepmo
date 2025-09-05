package com.example.OnePmo.controller;

import com.example.OnePmo.model.command.TaskCommand;
import com.example.OnePmo.model.dto.TaskDto;
import com.example.OnePmo.model.entity.Task;
import com.example.OnePmo.service.CustomOAuth2UserService;
import com.example.OnePmo.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class TaskController {

    @Autowired
    private CustomOAuth2UserService customOAuth2UserService;

    @Autowired
    private TaskService taskService;

    @GetMapping("/projects/{projectId}/tasks")
    public List<TaskDto> getAllTasks(Authentication authentication, @PathVariable Long projectId) {
        Long requestId = customOAuth2UserService.getAuthenticatedUserId(authentication);
        return taskService.getAllTasks(projectId, requestId);
    }

    @GetMapping("/projects/{projectId}/tasks/{id}")
    public TaskDto getTask(Authentication authentication, @PathVariable Long projectId, @PathVariable Long id) {
        Long requestId = customOAuth2UserService.getAuthenticatedUserId(authentication);
        return taskService.getTask(id, projectId, requestId);
    }

    @PostMapping("/projects/{projectId}/tasks")
    public void createTask(Authentication authentication, @PathVariable Long projectId, @RequestBody TaskCommand taskCommand) {
        Long requestId = customOAuth2UserService.getAuthenticatedUserId(authentication);
        taskService.createTask(taskCommand, projectId, requestId);
    }

    @PutMapping("/projects/{projectId}/tasks/{id}")
    public Task updateTask(Authentication authentication, @PathVariable Long id, @PathVariable Long projectId, @RequestBody TaskCommand taskCommand) {
        Long requestId = customOAuth2UserService.getAuthenticatedUserId(authentication);
        return taskService.updateTask(id, projectId, taskCommand, requestId);
    }

    @DeleteMapping("/projects/{projectId}/tasks/{id}")
    public void deleteTask(Authentication authentication, @PathVariable Long id, @PathVariable Long projectId) {
        Long requestId = customOAuth2UserService.getAuthenticatedUserId(authentication);
        taskService.deleteTask(id, projectId, requestId);
    }
}

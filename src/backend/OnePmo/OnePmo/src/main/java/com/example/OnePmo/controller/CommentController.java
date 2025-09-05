package com.example.OnePmo.controller;

import com.example.OnePmo.model.command.CommentCommand;
import com.example.OnePmo.model.dto.CommentDto;
import com.example.OnePmo.model.entity.Comment;
import com.example.OnePmo.service.CommentService;
import com.example.OnePmo.service.CustomOAuth2UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class CommentController {

    @Autowired
    private CustomOAuth2UserService customOAuth2UserService;


    private final CommentService commentService;

    @GetMapping("/tasks/{taskId}/comments")
    public List<CommentDto> getAllCommentsByTask(@PathVariable Long taskId) {
        return commentService.getAllCommentsByTask(taskId);
    }

    @GetMapping("/tasks/{taskId}/comments/{id}")
    public CommentDto getComment(@PathVariable Long id) {
        return commentService.getComment(id);
    }

    @PostMapping("/tasks/{taskId}/comments")
    public void createComment(Authentication authentication, @PathVariable Long taskId, @RequestBody CommentCommand commentCommand) {
        Long createdById = customOAuth2UserService.getAuthenticatedUserId(authentication);
        commentService.createComment(taskId, createdById, commentCommand);
    }

    @PutMapping("/tasks/{taskId}/comments/{id}")
    public Comment updateComment(Authentication authentication, @PathVariable Long id, @RequestBody CommentCommand commentCommand) {
        Long createdById = customOAuth2UserService.getAuthenticatedUserId(authentication);
        return commentService.updateComment(id, commentCommand, createdById);
    }

    @DeleteMapping("/tasks/{taskId}/comments/{id}")
    public void deleteComment(Authentication authentication, @PathVariable Long id) {
        Long createdById = customOAuth2UserService.getAuthenticatedUserId(authentication);
        commentService.deleteComment(id, createdById);
    }
}


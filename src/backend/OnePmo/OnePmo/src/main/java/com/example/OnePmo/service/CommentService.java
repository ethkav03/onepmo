package com.example.OnePmo.service;

import com.example.OnePmo.dao.CommentRepository;
import com.example.OnePmo.dao.TaskRepository;
import com.example.OnePmo.mapper.CustomModelMapper;
import com.example.OnePmo.model.command.CommentCommand;
import com.example.OnePmo.model.dto.CommentDto;
import com.example.OnePmo.model.entity.Comment;
import com.example.OnePmo.model.entity.Task;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CommentService {

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private CustomModelMapper mapper;
    public void createComment(Long taskId, Long createdById, CommentCommand commentCommand) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new EntityNotFoundException("Task with ID " + taskId + " not found"));

        Comment comment = new Comment(
                createdById,
                commentCommand.getContent(),
                task,
                LocalDateTime.now()
        );

        commentRepository.save(comment);
    }

    public CommentDto getComment(Long id) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Comment with ID " + id + " not found"));
        return mapper.toCommentDto(comment);
    }

    public List<CommentDto> getAllCommentsByTask(Long taskId) {
        return commentRepository.findByTaskId(taskId)
                .orElseThrow(() -> new EntityNotFoundException("No Comments found for Task ID: " + taskId))
                .stream()
                .map(mapper::toCommentDto)
                .collect(Collectors.toList());
    }

    public Comment updateComment(Long id, CommentCommand commentCommand, Long requestId) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Comment with ID " + id + " not found"));

        if (!comment.getUserId().equals(requestId)) {
            throw new AccessDeniedException("You are not authorised to update this comment.");
        }

        comment.setContent(commentCommand.getContent());
        comment.setCreated(LocalDateTime.now()); // Update timestamp
        return commentRepository.save(comment);
    }

    public void deleteComment(Long id, Long requestId) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Comment with ID " + id + " not found"));

        if (!comment.getUserId().equals(requestId)) {
            throw new AccessDeniedException("You are not authorised to delete this comment.");        }

        commentRepository.deleteById(id);
    }
}


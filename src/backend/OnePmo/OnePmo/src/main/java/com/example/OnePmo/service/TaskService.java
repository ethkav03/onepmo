package com.example.OnePmo.service;

import com.example.OnePmo.dao.ProjectRepository;
import com.example.OnePmo.dao.TaskRepository;
import com.example.OnePmo.mapper.CustomModelMapper;
import com.example.OnePmo.model.command.TaskCommand;
import com.example.OnePmo.model.dto.TaskDto;
import com.example.OnePmo.model.entity.Project;
import com.example.OnePmo.model.entity.Task;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TaskService {

    @Autowired
    private TaskRepository taskRepository;
    @Autowired
    private ProjectRepository projectRepository;
    @Autowired
    private CustomModelMapper mapper;


    @Cacheable(value = "task", key = "#id")
    public TaskDto getTask(Long id, Long projectId, Long requestId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new EntityNotFoundException("Project with ID " + projectId + " not found"));

        if (!project.getMembers().contains(requestId)) {
            throw new AccessDeniedException("You are not authorised to view this task.");
        }
        
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Task with ID " + id + " not found"));
        return mapper.toTaskDto(task);
    }

    @Cacheable(value = "tasks", key = "#projectId")
    public List<TaskDto> getAllTasks(Long projectId, Long requestId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new EntityNotFoundException("Project with ID " + projectId + " not found"));

        if (!project.getMembers().contains(requestId)) {
            throw new AccessDeniedException("You are not authorised to view this projects tasks.");
        }
        
        return taskRepository.findByProjectId(projectId)
                .orElseThrow(() -> new EntityNotFoundException("No tasks found for Project ID: " + projectId))
                .stream()
                .map(mapper::toTaskDto)
                .collect(Collectors.toList());
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "tasks", key = "#projectId"),
    })
    public void createTask(TaskCommand taskCommand, Long projectId, Long requestId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new EntityNotFoundException("Project with ID " + projectId + " not found"));

        if (!project.getMembers().contains(requestId)) {
            throw new AccessDeniedException("You are not authorised to create this task.");
        }

        Task task = new Task();
        task.setCustomTaskId(generateCustomTaskId(project.getProjectCode(), project.incrementCounter()));  // Assuming a method for custom task ID generation
        task.setTaskDescription(taskCommand.getTaskDescription());
        task.setCreatedById(requestId);
        task.setCreated(LocalDateTime.now());
        task.setDue(taskCommand.getDue());
        task.setStatus(taskCommand.getStatus());
        task.setTaskHeader(taskCommand.getTaskHeader());
        task.setAssignedTo(taskCommand.getAssignedTo());
        task.setProject(project);

        projectRepository.save(project);
        taskRepository.save(task);
    }

    @Caching(evict = {
            @CacheEvict(value = "tasks", key = "#projectId"),
            @CacheEvict(value = "task", key = "#id"),
    })
    public Task updateTask(Long id, Long projectId, TaskCommand taskCommand, Long requestId) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Task with ID " + id + " not found"));

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new EntityNotFoundException("Project with ID " + projectId + " not found"));

        if (!project.getMembers().contains(requestId)) {
            throw new AccessDeniedException("You are not authorised to update this task.");
        }


        task.setTaskHeader(taskCommand.getTaskHeader());
        task.setTaskDescription(taskCommand.getTaskDescription());
        task.setDue(taskCommand.getDue());
        task.setStatus(taskCommand.getStatus());
        task.setAssignedTo(taskCommand.getAssignedTo());

        return taskRepository.save(task);
    }


    @Caching(evict = {
            @CacheEvict(value = "tasks", key = "#projectId"),
            @CacheEvict(value = "task", key = "#id"),
    })
    public void deleteTask(Long id, Long projectId, Long requestId) {
        if (!taskRepository.existsById(id)) {
            throw new EntityNotFoundException("Task with ID " + id + " not found");
        }

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new EntityNotFoundException("Project with ID " + projectId + " not found"));

        if (!project.getMembers().contains(requestId)) {
            throw new AccessDeniedException("You are not authorised to delete this task.");
        }

        taskRepository.deleteById(id);
    }

    private String generateCustomTaskId(String code, Long number) {
        return code + "-" + number;
    }
}

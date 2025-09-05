package com.example.OnePmo.dao;

import com.example.OnePmo.model.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task, Long> {
    Optional<List<Task>> findByProjectId(Long projectId);
}

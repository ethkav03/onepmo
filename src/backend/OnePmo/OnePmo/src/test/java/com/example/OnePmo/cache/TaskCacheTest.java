package com.example.OnePmo.cache;

import com.example.OnePmo.dao.TaskRepository;
import com.example.OnePmo.model.command.TaskCommand;
import com.example.OnePmo.model.dto.TaskDto;
import com.example.OnePmo.service.TaskService;
import com.example.OnePmo.dataLoaders.TestDataLoader;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertNull;

@SpringBootTest
@ActiveProfiles("postgresTest")
@AutoConfigureMockMvc
public class TaskCacheTest {
    @Autowired
    private TaskService taskService;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private CacheManager cacheManager;
    @Autowired
    private EntityManager entityManager;
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private TestDataLoader dataLoader;

    @BeforeEach
    void setUp() {
        dataLoader.loadCompanies();
        dataLoader.loadTasks();
        dataLoader.loadUsers();
    }

    @AfterEach
    void tearDown() {
        cacheManager.getCache("task").clear();
        cacheManager.getCache("tasks").clear();
        dataLoader.clearTasks();
        dataLoader.clearProjects();
        dataLoader.clearCompanies();
    }

    @Test
    @Transactional
    void testSaveTask() {
        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        dataLoader.projectA1.setCompany(dataLoader.company1);
        dataLoader.projectA2.setCompany(dataLoader.company1);
        dataLoader.projectA1.setMembers(List.of(dataLoader.user1.getId()));
        dataLoader.saveProjects();
        dataLoader.taskA1.setProject(dataLoader.projectA1);
        dataLoader.taskA2.setProject(dataLoader.projectA1);
        dataLoader.saveTasks();
        entityManager.flush();
        entityManager.clear();

        Long id = dataLoader.taskA1.getId();
        Long requestId = dataLoader.user1.getId();
        Long projectId = dataLoader.projectA1.getId();

        TaskDto result = taskService.getTask(id, projectId, requestId);

        assertNotNull(result);
        assertEquals(dataLoader.taskA1.getTaskHeader(), result.getTaskHeader());
        assertNotNull(taskRepository.findAll());
        assertFalse(taskRepository.findAll().isEmpty(), "Tasks are not saved in the database");
    }

    @Test
    @Transactional
    public void testGetTaskCache() {
        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        dataLoader.projectA1.setCompany(dataLoader.company1);
        dataLoader.projectA2.setCompany(dataLoader.company1);
        dataLoader.projectA1.setMembers(List.of(dataLoader.user1.getId()));
        dataLoader.saveProjects();
        dataLoader.taskA1.setProject(dataLoader.projectA1);
        dataLoader.taskA2.setProject(dataLoader.projectA1);
        dataLoader.saveTasks();
        Long taskId = dataLoader.taskA1.getId();
        Long projectId = dataLoader.projectA1.getId();
        Long requestId = dataLoader.user1.getId();

        TaskDto firstCallResult = taskService.getTask(taskId, projectId, requestId);
        Cache cache = cacheManager.getCache("task");
        TaskDto cachedResult = cache.get(taskId, TaskDto.class);

        assertNotNull(cachedResult, "Cache should contain the task");
        assertEquals(firstCallResult, cachedResult);

        TaskDto secondCallResult = taskService.getTask(taskId, projectId, requestId);

        assertEquals(firstCallResult, secondCallResult, "Second call should return cached result");
    }

    @Test
    @Transactional
    public void testGetTasksCache() {
        dataLoader.saveCompanies();
        dataLoader.projectA1.setCompany(dataLoader.company1);
        dataLoader.projectA2.setCompany(dataLoader.company1);
        dataLoader.projectA1.setMembers(List.of(dataLoader.user1.getId()));
        dataLoader.saveProjects();
        dataLoader.taskA1.setProject(dataLoader.projectA1);
        dataLoader.taskA2.setProject(dataLoader.projectA1);
        dataLoader.saveTasks();
        Long projectId = dataLoader.projectA1.getId();
        Long requestId = dataLoader.user1.getId();

        List<TaskDto> firstCallResult = taskService.getAllTasks(projectId, requestId);
        Cache cache = cacheManager.getCache("tasks");
        assertNotNull(cache, "Cache should not be null");

        Cache.ValueWrapper wrapper = cache.get(projectId);
        assertNotNull(wrapper, "Cache entry should not be null");
        List<TaskDto> cachedResult = (List<TaskDto>) wrapper.get();

        assertNotNull(cachedResult, "Cache should contain the tasks");
        assertEquals(firstCallResult, cachedResult);

        List<TaskDto> secondCallResult = taskService.getAllTasks(projectId, requestId);

        assertEquals(firstCallResult, secondCallResult, "Second call should return cached result");
    }

    @Test
    @Transactional
    public void testCreateTaskCache() {

        dataLoader.loadTaskCommands();
        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        dataLoader.projectA1.setCompany(dataLoader.company1);
        dataLoader.projectA1.setTaskCounter(10L);
        dataLoader.projectA1.setMembers(List.of(dataLoader.user1.getId()));
        dataLoader.projectA2.setCompany(dataLoader.company1);
        dataLoader.saveProjects();
        dataLoader.taskA1.setProject(dataLoader.projectA1);
        dataLoader.taskA2.setProject(dataLoader.projectA1);
        dataLoader.saveTasks();
        Long projectId = dataLoader.projectA1.getId();

        Cache tasksCache = cacheManager.getCache("tasks");

        tasksCache.put(projectId, dataLoader.company1);

        assertNotNull(tasksCache, "Cache should not be null");

        taskService.createTask(dataLoader.taskCommand1, projectId, dataLoader.user1.getId());

        assertNull(tasksCache.get(projectId), "Cache should be evicted after creation");
    }

    @Test
    @Transactional
    public void testCacheEvictOnDelete() {
        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        dataLoader.projectA1.setCompany(dataLoader.company1);
        dataLoader.projectA2.setCompany(dataLoader.company1);
        dataLoader.projectA1.setMembers(List.of(dataLoader.user1.getId()));
        dataLoader.saveProjects();
        dataLoader.taskA1.setProject(dataLoader.projectA1);
        dataLoader.taskA2.setProject(dataLoader.projectA1);
        dataLoader.saveTasks();
        Long projectId = dataLoader.projectA1.getId();
        Long taskId = dataLoader.taskA1.getId();
        Long requestId = dataLoader.user1.getId();

        taskService.getTask(taskId, projectId, requestId);
        taskService.getAllTasks(projectId, requestId);

        Cache taskCache = cacheManager.getCache("task");
        Cache tasksCache = cacheManager.getCache("tasks");

        assertNotNull(taskCache.get(taskId, TaskDto.class), "Cache should contain the task");
        assertNotNull(tasksCache.get(projectId), "Cache should contain the task");

        // Evict cache
        taskService.deleteTask(taskId, projectId, requestId);

        // Verify cache evicted
        assertNull(taskCache.get(taskId, TaskDto.class), "Cache should be evicted after delete");
        assertNull(tasksCache.get(projectId), "Cache should be evicted after delete");
    }

    @Test
    @Transactional
    public void testCacheEvictOnUpdate() {
        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        dataLoader.projectA1.setCompany(dataLoader.company1);
        dataLoader.projectA2.setCompany(dataLoader.company1);
        dataLoader.projectA1.setMembers(List.of(dataLoader.user1.getId()));
        dataLoader.saveProjects();
        dataLoader.taskA1.setProject(dataLoader.projectA1);
        dataLoader.taskA2.setProject(dataLoader.projectA1);
        dataLoader.saveTasks();
        Long projectId = dataLoader.projectA1.getId();
        Long taskId = dataLoader.taskA1.getId();
        Long requestId = dataLoader.user1.getId();

        taskService.getTask(taskId, projectId, requestId);
        taskService.getAllTasks(projectId, requestId);

        Cache taskCache = cacheManager.getCache("task");
        Cache tasksCache = cacheManager.getCache("tasks");

        assertNotNull(taskCache.get(taskId, TaskDto.class), "Cache should contain the task");
        assertNotNull(tasksCache.get(projectId), "Cache should contain the task");

        // Evict cache
        TaskCommand taskCommand = TaskCommand.builder()
                .taskHeader("new name")
                .build();
        taskService.updateTask(dataLoader.taskA1.getId(), projectId, taskCommand, requestId);

        // Verify cache evicted
        assertNull(taskCache.get(taskId, TaskDto.class), "Cache should be evicted after delete");
        assertNull(tasksCache.get(projectId), "Cache should be evicted after delete");
    }
}

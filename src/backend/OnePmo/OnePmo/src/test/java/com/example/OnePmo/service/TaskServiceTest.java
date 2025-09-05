package com.example.OnePmo.service;

import com.example.OnePmo.dao.ProjectRepository;
import com.example.OnePmo.dao.TaskRepository;
import com.example.OnePmo.mapper.CustomModelMapper;
import com.example.OnePmo.model.command.TaskCommand;
import com.example.OnePmo.model.dto.TaskDto;
import com.example.OnePmo.model.entity.Project;
import com.example.OnePmo.model.entity.Task;
import com.example.OnePmo.dataLoaders.TestDataLoader;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private CustomModelMapper mapper;

    @InjectMocks
    private TaskService taskService;

    @Autowired
    private TestDataLoader dataLoader;

    @BeforeEach
    void setUp() {
        dataLoader.loadUsers();
        dataLoader.loadProjects();
    }

    @AfterEach
    void tearDown() {
    }

    @Test
    void testGetTask() {
        Task task = new Task();
        task.setId(1L);
        task.setTaskHeader("Sample Task");

        Project project = dataLoader.projectA1;
        Long requestId = dataLoader.user1.getId();
        project.setMembers(List.of(requestId));

        TaskDto taskDto = new TaskDto();
        taskDto.setId(1L);
        taskDto.setTaskHeader("Sample Task");

        given(taskRepository.findById(task.getId())).willReturn(Optional.of(task));
        given(projectRepository.findById(project.getId())).willReturn(Optional.of(project));
        given(mapper.toTaskDto(task)).willReturn(taskDto);

        TaskDto result = taskService.getTask(task.getId(), project.getId(), requestId);

        assertThat(result).isNotNull();
        assertThat(result.getTaskHeader()).isEqualTo("Sample Task");
        verify(projectRepository, times(1)).findById(project.getId());
        verify(taskRepository, times(1)).findById(task.getId());
    }
    @Test
    void testGetTask_NotAProjectMember() {
        Task task = new Task();
        task.setId(1L);

        Project project = dataLoader.projectA1;
        Long requestId = dataLoader.user3.getId();
        project.setMembers(List.of(dataLoader.user1.getId()));


        given(projectRepository.findById(project.getId())).willReturn(Optional.of(project));

        AccessDeniedException exception = assertThrows(AccessDeniedException.class,
                () -> taskService.getTask(task.getId(), project.getId(), requestId));
        assertEquals("You are not authorised to view this task.", exception.getMessage());


        verify(projectRepository, times(1)).findById(project.getId());
    }

    @Test
    void testGetTask_NotFound() {
        Project project = dataLoader.projectA1;
        Long requestId = dataLoader.user1.getId();
        project.setMembers(List.of(requestId));

        Long invalidId = 999L;
        given(projectRepository.findById(project.getId())).willReturn(Optional.of(project));
        given(taskRepository.findById(invalidId)).willReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> taskService.getTask(invalidId, project.getId(), requestId));
    }

    @Test
    void testGetAllTasks() {
        Long requestId = dataLoader.user1.getId();
        Project project = new Project();
        project.setId(1L);
        project.setMembers(List.of(requestId));

        Task task1 = new Task();
        task1.setId(1L);
        Task task2 = new Task();
        task2.setId(2L);

        TaskDto taskDto1 = new TaskDto();
        taskDto1.setId(1L);
        TaskDto taskDto2 = new TaskDto();
        taskDto2.setId(2L);

        given(projectRepository.findById(project.getId())).willReturn(Optional.of(project));
        given(taskRepository.findByProjectId(project.getId())).willReturn(Optional.of(Arrays.asList(task1, task2)));
        given(mapper.toTaskDto(task1)).willReturn(taskDto1);
        given(mapper.toTaskDto(task2)).willReturn(taskDto2);

        List<TaskDto> result = taskService.getAllTasks(project.getId(), requestId);

        assertThat(result).hasSize(2);
        verify(projectRepository, times(1)).findById(project.getId());
        verify(taskRepository, times(1)).findByProjectId(project.getId());
    }

    @Test
    void testCreateTask() {
        Project project = dataLoader.projectA1;
        Long requestId = dataLoader.user1.getId();
        project.setMembers(List.of(requestId));

        TaskCommand taskCommand = new TaskCommand();
        taskCommand.setTaskHeader("New Task");
        taskCommand.setDue(LocalDate.now());

        Task task = new Task();
        task.setTaskHeader("New Task");

        given(projectRepository.findById(project.getId())).willReturn(Optional.of(project));
        given(mapper.toTask(taskCommand)).willReturn(task);
        given(taskRepository.save(any(Task.class))).willReturn(task);

        taskService.createTask(taskCommand, project.getId(), requestId);

        verify(projectRepository, times(1)).findById(project.getId());
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    @Test
    void testCreateTask_NotAProjectMember() {
        Project project = dataLoader.projectA1;
        Long requestId = dataLoader.user1.getId();
        project.setMembers(List.of());

        TaskCommand taskCommand = new TaskCommand();

        given(projectRepository.findById(project.getId())).willReturn(Optional.of(project));

        AccessDeniedException exception = assertThrows(AccessDeniedException.class,
                () -> taskService.createTask(taskCommand, project.getId(), requestId));
        assertEquals("You are not authorised to create this task.", exception.getMessage());

        verify(projectRepository, times(1)).findById(project.getId());
    }

    @Test
    void testUpdateTask() {
        Long requestId = dataLoader.user1.getId();
        dataLoader.projectA1.setMembers(List.of(requestId));

        TaskCommand taskCommand = new TaskCommand();
        taskCommand.setTaskHeader("Updated Task Header");
        taskCommand.setTaskDescription("Updated Task Description");
        taskCommand.setDue(LocalDate.now().plusDays(1));

        Task existingTask = new Task();
        existingTask.setId(1L);
        existingTask.setTaskHeader("Original Task Header");
        existingTask.setTaskDescription("Original Task Description");

        given(taskRepository.findById(1L)).willReturn(Optional.of(existingTask));
        given(projectRepository.findById(dataLoader.projectA1.getId())).willReturn(Optional.of(dataLoader.projectA1));
        given(taskRepository.save(any(Task.class))).willReturn(existingTask);

        Task result = taskService.updateTask(1L, dataLoader.projectA1.getId(), taskCommand, requestId);

        assertThat(result).isNotNull();
        assertThat(result.getTaskHeader()).isEqualTo("Updated Task Header");
        assertThat(result.getTaskDescription()).isEqualTo("Updated Task Description");
        verify(taskRepository, times(1)).findById(1L);
        verify(projectRepository, times(1)).findById(dataLoader.projectA1.getId());
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    @Test
    void testUpdateTask_NotAProjectMember() {
        Long requestId = dataLoader.user1.getId();
        dataLoader.projectA1.setMembers(List.of());

        TaskCommand taskCommand = new TaskCommand();

        Task existingTask = new Task();

        given(taskRepository.findById(1L)).willReturn(Optional.of(existingTask));
        given(projectRepository.findById(dataLoader.projectA1.getId())).willReturn(Optional.of(dataLoader.projectA1));

        AccessDeniedException exception = assertThrows(AccessDeniedException.class,
                () -> taskService.updateTask(1L, dataLoader.projectA1.getId(), taskCommand, requestId));
        assertEquals("You are not authorised to update this task.", exception.getMessage());

        verify(taskRepository, times(1)).findById(1L);
        verify(projectRepository, times(1)).findById(dataLoader.projectA1.getId());
    }

    @Test
    void testDeleteTask() {
        Long requestId = dataLoader.user1.getId();
        Long projectId = dataLoader.projectA1.getId();

        dataLoader.projectA1.setMembers(List.of(requestId));

        Task task = new Task();
        task.setId(1L);

        given(taskRepository.existsById(task.getId())).willReturn(true);
        given(projectRepository.findById(projectId)).willReturn(Optional.of(dataLoader.projectA1));


        taskService.deleteTask(task.getId(), projectId, requestId);

        verify(taskRepository, times(1)).deleteById(task.getId());
        verify(projectRepository, times(1)).findById(projectId);
        verify(taskRepository, times(1)).existsById(task.getId());
    }

    @Test
    void testDeleteTask_NotAProjectMember() {
        Long requestId = dataLoader.user1.getId();
        Long projectId = dataLoader.projectA1.getId();
        dataLoader.projectA1.setMembers(List.of());

        Task task = new Task();
        task.setId(1L);

        given(taskRepository.existsById(task.getId())).willReturn(true);
        given(projectRepository.findById(projectId)).willReturn(Optional.of(dataLoader.projectA1));

        AccessDeniedException exception = assertThrows(AccessDeniedException.class,
                () -> taskService.deleteTask(task.getId(), projectId, requestId));
        assertEquals("You are not authorised to delete this task.", exception.getMessage());

        verify(projectRepository, times(1)).findById(projectId);
        verify(taskRepository, times(1)).existsById(task.getId());
    }

    @Test
    void testDeleteTask_NotFound() {
        Long invalidId = 999L;
        Long requestId = dataLoader.user1.getId();
        given(taskRepository.existsById(invalidId)).willReturn(false);

        assertThrows(EntityNotFoundException.class, () -> taskService.deleteTask(invalidId, 2L, requestId));
    }
}


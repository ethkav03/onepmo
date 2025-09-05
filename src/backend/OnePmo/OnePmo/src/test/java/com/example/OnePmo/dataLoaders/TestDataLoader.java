package com.example.OnePmo.dataLoaders;

import com.example.OnePmo.dao.*;
import com.example.OnePmo.mapper.CustomModelMapper;
import com.example.OnePmo.model.command.*;
import com.example.OnePmo.model.dto.*;
import com.example.OnePmo.model.entity.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.api.client.util.DateTime;
import com.google.api.services.calendar.model.TimePeriod;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

@Component
@NoArgsConstructor
public class TestDataLoader {

    @Autowired
    CustomModelMapper mapper;

    @Autowired
    CompanyRepository companyRepository;

    @Autowired
    ProjectRepository projectRepository;

    @Autowired
    DepartmentRepository departmentRepository;

    @Autowired
    TaskRepository taskRepository;

    @Autowired
    CommentRepository commentRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    MeetingTranscriptRepository transcriptRepository;

    // User instances
    public User user1;
    public User user2;
    public User user3;

    public UserDto userDto1;
    public UserDto userDto2;
    public UserDto userDto3;

    // Company instances
    public Company company1;
    public Company company2;

    public CompanyDto companyDto1;
    public CompanyDto companyDto2;

    // Project instances
    public Project projectA1;
    public Project projectA2;

    public ProjectDto projectDtoA1;
    public ProjectDto projectDtoA2;


    public Project projectB1;
    public Project projectB2;

    public ProjectCommand projectCommand1;
    public ProjectCommand projectCommand2;


    // Department instances
    public Department departmentA1;
    public Department departmentA2;
    public DepartmentDto departmentDtoA1;
    public DepartmentDto departmentDtoA2;
    public Department departmentB1;
    public Department departmentB2;
    public DepartmentCommand departmentCommand1;
    public DepartmentCommand departmentCommand2;

    // Task instances
    public Task taskA1;
    public Task taskA2;
    public TaskDto taskDtoA1;
    public TaskDto taskDtoA2;

    public Task taskB1;
    public Task taskB2;

    public TaskCommand taskCommand1;
    public TaskCommand taskCommand2;
    // Comment instances
    public Comment commentA1;
    public Comment commentA2;

    public CommentDto commentDtoA1;
    public CommentDto commentDtoA2;

    public Comment commentB1;
    public Comment commentB2;
    public CommentCommand commentCommand1;
    public CommentCommand commentCommand2;


    // Transcript instances
    public MeetingTranscript transcript1;
    public MeetingTranscript transcript2;

    public MeetingTranscriptDto transcriptDto1;
    public MeetingTranscriptDto transcriptDto2;
    public MeetingTranscriptCommand transcriptCommand;

    public  MeetingSummary meetingSummary1;
    public  MeetingSummary meetingSummary2;

    public HashMap<String, List<TimePeriod>> busyTimes;


    // Method to load Companies
    public void loadCompanies() {
        if (company1 == null && company2 == null) {
            company1 = Company.builder()
                    .id(101L)
                    .name("PK Solutions")
                    .ownerId(1L)
                    .build();

            companyDto1 = CompanyDto.builder()
                    .id(company1.getId())
                    .name(company1.getName())
                    .build();

            company2 = Company.builder()
                    .id(102L)
                    .name("Voltech LTD")
                    .ownerId(2L)
                    .build();

            companyDto2 = CompanyDto.builder()
                    .id(company2.getId())
                    .name(company2.getName())
                    .build();
        }
    }

    public void saveCompanies() {
        if (company1 == null || company2 == null) {
            loadCompanies();
        }

        // Save to the database only if not already saved
        if (companyRepository.findAll().isEmpty()) {
            company1 = companyRepository.save(company1);
            company2 = companyRepository.save(company2);
        }
    }

    public void clearCompanies() {
        companyRepository.deleteAll();
    }

    // Method to load Users
    public void loadUsers() {
        loadCompanies();
        if (user1 == null && user2 == null) {
            user1 = User.builder()
                    .id(1L)
                    .firstName("Alice")
                    .lastName("Smith")
                    .email("alice@gmail.com")
                    .companyId(company1.getId())
                    .admin(true)
                    .build();

            userDto1 = UserDto.builder()
                    .id(1L)
                    .firstName("Alice")
                    .lastName("Smith")
                    .email("alice@gmail.com")
                    .companyId(company1.getId())
                    .admin(true)
                    .build();

            user2 = User.builder()
                    .id(2L)
                    .firstName("Bob")
                    .lastName("Johnson")
                    .email("bob@gmail.com")
                    .companyId(company2.getId())
                    .admin(true)
                    .build();

            userDto2 = UserDto.builder()
                    .id(2L)
                    .firstName("Bob")
                    .lastName("Johnson")
                    .email("bob@gmail.com")
                    .companyId(company2.getId())
                    .admin(true)
                    .build();


            user3 = User.builder()
                    .id(3L)
                    .firstName("Conor")
                    .lastName("Clark")
                    .email("Conor@gmail.com")
                    .build();

            userDto3 = mapper.toUserDto(user3);

        }
    }

    public void saveUsers() {
        if (user1 == null || user2 == null) {
            loadUsers();
        }

        if (userRepository.findAll().isEmpty()) {
            user1 = userRepository.save(user1);
            user2 = userRepository.save(user2);
            user3 = userRepository.save(user3);
        }
    }

    public void clearUsers() {
        userRepository.deleteAll();
    }

    // Method to load Project data
    public void loadProjects() {
        if (company1 == null) {
            loadCompanies();
        }
        if (projectA1 == null && projectA2 == null && projectB1 == null && projectB2 == null) {
            projectA1 = Project.builder()
                    .id(201L)
                    .projectName("Project A1")
                    .projectCode("A1")
                    .projectApprover(1L)
                    .projectLead(1L)
                    .description("A project for A")
                    .createdById(1L)
                    .company(company1)
                    .build();

            projectDtoA1 = mapper.toProjectDto(projectA1);

            projectA2 = Project.builder()
                    .id(202L)
                    .projectName("Project A2")
                    .projectCode("A2")
                    .projectApprover(1L)
                    .projectLead(1L)
                    .description("A project for A")
                    .createdById(1L)
                    .company(company1)
                    .build();

            projectDtoA2 = mapper.toProjectDto(projectA2);

            projectB1 = Project.builder()
                    .id(211L)
                    .projectName("Project B1")
                    .projectCode("B1")
                    .projectApprover(2L)
                    .projectLead(2L)
                    .description("A project for B")
                    .createdById(2L)
                    .company(company2)
                    .build();

            projectB2 = Project.builder()
                    .id(212L)
                    .projectName("Project B2")
                    .projectCode("B2")
                    .projectApprover(2L)
                    .projectLead(2L)
                    .description("A project for B")
                    .createdById(2L)
                    .company(company2)
                    .build();
        }
    }

    public void saveProjects() {
        if (projectA1 == null || projectA2 == null) {
            loadProjects();
        }

        if (projectRepository.findAll().isEmpty()) {
            projectA1 = projectRepository.save(projectA1);
            projectA2 = projectRepository.save(projectA2);
        }
    }
    public Project saveProject(Project project) {
        return projectRepository.save(project);
    }

    public void clearProjects() {
        projectRepository.deleteAll();
    }
    public void resetProjects() {
        this.projectA1 = null;
        this.projectA2 = null;
        this.projectB1 = null;
        this.projectB2 = null;
    }

    // Method to load Department data
    public void loadDepartments() {
        loadCompanies();
        if (departmentA1 == null && departmentA2 == null && departmentB1 == null && departmentB2 == null) {
            departmentA1 = Department.builder()
                    .id(301L)
                    .name("IT")
                    .company(company1)
                    .build();

            departmentDtoA1 = mapper.toDepartmentDto(departmentA1);

            departmentA2 = Department.builder()
                    .id(302L)
                    .name("HR")
                    .company(company1)
                    .build();
            departmentDtoA2 = mapper.toDepartmentDto(departmentA2);

            departmentB1 = Department.builder()
                    .id(311L)
                    .name("IT")
                    .company(company2)
                    .build();

            departmentB2 = Department.builder()
                    .id(312L)
                    .name("HR")
                    .company(company2)
                    .build();
        }
    }

    public void saveDepartments() {
        if (departmentA1 == null || departmentA2 == null) {
            loadDepartments();
        }

        // Save to the database only if not already saved
        if (departmentRepository.findAll().isEmpty()) {
            departmentA1 = departmentRepository.save(departmentA1);
            departmentA2 = departmentRepository.save(departmentA2);
        }
    }

    public Department saveDepartment(Department department) {
        return departmentRepository.save(department);
    }

    public void clearDepartments() {
        departmentRepository.deleteAll();
    }

    // Method to load Task data
    public void loadTasks() {
        loadProjects();
        if (taskA1 == null && taskA2 == null & taskB1 == null && taskB2 == null) {
            taskA1 = Task.builder()
                    .id(401L)
                    .customTaskId("A1-1")
                    .taskHeader("Task 1")
                    .taskDescription("First test task")
                    .project(projectA1)
                    .createdById(1L)
                    .build();
            taskDtoA1 = mapper.toTaskDto(taskA1);

            taskA2 = Task.builder()
                    .id(402L)
                    .customTaskId("A2-1")
                    .taskHeader("Task 2")
                    .taskDescription("Second test task")
                    .project(projectA2)
                    .createdById(1L)
                    .build();
            taskDtoA2 = mapper.toTaskDto(taskA2);

            taskB1 = Task.builder()
                    .id(411L)
                    .customTaskId("B1-1")
                    .taskHeader("Task 1")
                    .taskDescription("First test task")
                    .project(projectB1)
                    .createdById(2L)
                    .build();

            taskB2 = Task.builder()
                    .id(412L)
                    .customTaskId("B2-1")
                    .taskHeader("Task 2")
                    .taskDescription("Second test task")
                    .project(projectB2)
                    .createdById(2L)
                    .build();
        }
    }

    public void saveTasks() {
        if (taskA1 == null || taskA2 == null) {
            loadDepartments();
        }

        // Save to the database only if not already saved
        if (taskRepository.findAll().isEmpty()) {
            taskA1 = taskRepository.save(taskA1);
            taskA2 = taskRepository.save(taskA2);
        }
    }
    public Task saveTask(Task task) {
        return taskRepository.save(task);
    }

    public Comment saveComment(Comment comment) {
        return commentRepository.save(comment);
    }

    public void clearTasks() {
        taskRepository.deleteAll();
    }
    public void clearComments() {
        commentRepository.deleteAll();
    }

    // Method to load Comment data
    public void loadComments() {
        loadUsers();
        loadTasks();
        if (commentA1 == null && commentA2 == null && commentB1 == null && commentB2 == null) {
            commentA1 = Comment.builder()
                    .id(501L)
                    .userId(user1.getId())
                    .content("This is a test comment")
                    .task(taskA1)
                    .build();
            commentDtoA1 = mapper.toCommentDto(commentA1);

            commentA2 = Comment.builder()
                    .id(502L)
                    .userId(user1.getId())
                    .content("This is a test comment")
                    .task(taskA2)
                    .build();
            commentDtoA2 = mapper.toCommentDto(commentA2);

            commentB1 = Comment.builder()
                    .id(511L)
                    .userId(user2.getId())
                    .content("This is a test comment")
                    .task(taskB1)
                    .build();

            commentB2 = Comment.builder()
                    .id(512L)
                    .userId(user2.getId())
                    .content("This is a test comment")
                    .task(taskB2)
                    .build();
        }
    }


    // Method to load Transcript data
    public void loadTranscripts() throws JsonProcessingException {
        loadProjects();
        loadSummaries();
        if (transcript1 == null && transcript2 == null) {
            String content = new ObjectMapper().writeValueAsString(meetingSummary1);
            transcript1 = MeetingTranscript.builder()
                    .id(601L)
                    .title("Title 1")
                    .content(content)
                    .project(projectA1)
                    .build();

            transcriptDto1 = mapper.toMeetingTranscriptDto(transcript1);

            transcript2 = MeetingTranscript.builder()
                    .id(611L)
                    .title("Title 2")
                    .content("Transcript for project meeting")
                    .project(projectB1)
                    .build();
            transcriptDto2 = mapper.toMeetingTranscriptDto(transcript2);
        }
    }

    public void loadSummaries(){
        if (meetingSummary1 == null && meetingSummary2 == null) {
            meetingSummary1 = MeetingSummary.builder()
                    .decisionsMade(List.of("decision1"))
                    .topicsDiscussed(List.of("topic1"))
                    .actionItems(List.of(new MeetingSummary.ActionItem("task", "owner", "duedate")))
                    .build();

            meetingSummary2 = MeetingSummary.builder()
                    .decisionsMade(List.of("decision1"))
                    .topicsDiscussed(List.of("topic1"))
                    .actionItems(List.of(new MeetingSummary.ActionItem("task", "owner", "duedate")))
                    .build();

        }
    }

    public void loadProjectCommands() {

        projectCommand1 = ProjectCommand.builder()
                .projectName("Project New A")
                .projectCode("AA")
                .description("Updated description")
                .projectLead(1L)
                .projectApprover(1L)
                .members(List.of())
                .build();

        projectCommand2 = ProjectCommand.builder()
                .projectName("Project New A2")
                .projectCode("AAA")
                .description("Updated description")
                .projectLead(1L)
                .projectApprover(1L)
                .members(List.of())
                .build();

    }

    public void loadTaskCommands() {

        taskCommand1 = TaskCommand.builder()
                .taskHeader("New Task 1")
                .taskDescription("Updated description")
                .due(LocalDate.now().plusDays(10))
                .status(Status.NEW)
                .assignedTo(Arrays.asList("Bob"))
                .build();

        taskCommand2 = TaskCommand.builder()
                .taskHeader("Task 1")
                .taskDescription("First test task")
                .due(LocalDate.now().plusDays(10))
                .status(Status.NEW)
                .assignedTo(Arrays.asList("Bob"))
                .build();
    }

    public void loadDepartmentCommands() {
        departmentCommand1 = DepartmentCommand.builder()
                .name("Sales")
                .build();

        departmentCommand2 = DepartmentCommand.builder()
                .name("Automation")
                .build();

    }

    public void loadCommentCommands() {
        commentCommand1 = CommentCommand.builder()
                .content("First Comment")
                .build();

        commentCommand2 = CommentCommand.builder()
                .content("Updated Comment")
                .build();

    }

    public void loadTranscriptCommands() {
        transcriptCommand = MeetingTranscriptCommand.builder()
                .title("Command Title")
                .content("Transcript Command Content")
                .build();
    }

    public void clearTranscripts() {
        transcriptRepository.deleteAll();
    }

    public MeetingTranscript saveTranscript(MeetingTranscript transcript) {
        return transcriptRepository.save(transcript);
    }
}


package com.example.OnePmo.mapper;

import com.example.OnePmo.model.command.*;
import com.example.OnePmo.model.dto.*;
import com.example.OnePmo.model.entity.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CustomModelMapperTest {

    private CustomModelMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = Mappers.getMapper(CustomModelMapper.class);
    }

    @Test
    void testToUserDto() {
        User user = User.builder()
                .id(1L)
                .firstName("John")
                .lastName("Doe")
                .email("johndoe@example.com")
                .companyId(10L)
                .admin(true)
                .build();

        UserDto dto = mapper.toUserDto(user);

        assertEquals("John", dto.getFirstName());
        assertEquals("Doe", dto.getLastName());
        assertEquals("johndoe@example.com", dto.getEmail());
        assertEquals(10L, dto.getCompanyId());
        assertTrue(dto.isAdmin());
    }

    @Test
    void testToUserDto_Null() {
       UserDto dto = mapper.toUserDto(null);

       assertNull(dto);
    }

    @Test
    void testToUser() {
        UserCommand command = new UserCommand();
        command.setFirstName("Jane");
        command.setLastName("Smith");
        command.setEmail("jane@example.com");

        User user = mapper.toUser(command);

        assertEquals("Jane", user.getFirstName());
        assertEquals("Smith", user.getLastName());
        assertEquals("jane@example.com", user.getEmail());
    }

    @Test
    void testToUser_Null() {
        User user = mapper.toUser(null);

        assertNull(user);
    }

    @Test
    void testToUserDtoList_Null() {
        List<UserDto> users = mapper.toUserDtoList(null);

        assertNull(users);
    }

    @Test
    void testToTask() {
        TaskCommand command = new TaskCommand();
        command.setTaskDescription("Complete the report");
        command.setAssignedTo(List.of("John"));

        Task task = mapper.toTask(command);

        assertEquals("Complete the report", task.getTaskDescription());
    }

    @Test
    void testToTask_Null() {
        Task task = mapper.toTask(null);

        assertNull(task);
    }

    @Test
    void testToTaskDto_Null() {
        TaskDto task = mapper.toTaskDto(null);

        assertNull(task);
    }

    @Test
    void testToMeetingTranscript() {
        MeetingTranscriptCommand command = new MeetingTranscriptCommand();
        command.setTitle("Weekly Sync");
        command.setContent("Discussion on tasks");

        MeetingTranscript transcript = mapper.toMeetingtranscript(command);

        assertEquals("Weekly Sync", transcript.getTitle());
        assertEquals("Discussion on tasks", transcript.getContent());
    }

    @Test
    void testToMeetingTranscript_Null() {
       MeetingTranscript transcript = mapper.toMeetingtranscript(null);

        assertNull(transcript);
    }

    @Test
    void testToComment() {
        CommentCommand command = new CommentCommand();
        command.setContent("Nice work!");

        Comment comment = mapper.toComment(command);

        assertEquals("Nice work!", comment.getContent());
    }

    @Test
    void testToComment_Null() {
        Comment comment = mapper.toComment(null);

        assertNull(comment);
    }

    @Test
    void testCommentsToIds() {
        Comment c1 = Comment.builder().id(1L).build();
        Comment c2 = Comment.builder().id(2L).build();
        List<Long> ids = mapper.commentsToIds(List.of(c1, c2));
        assertEquals(List.of(1L, 2L), ids);
    }

    @Test
    void testCommentsToIds_Null() {
        List<Long> ids = mapper.commentsToIds(null);
        assertNull(ids);
    }

    @Test
    void testProjectsToIds() {
        Project p1 = Project.builder().id(10L).build();
        Project p2 = Project.builder().id(20L).build();
        List<Long> ids = mapper.projectsToIds(List.of(p1, p2));
        assertEquals(List.of(10L, 20L), ids);
    }

    @Test
    void testProjectsToIds_Null() {
        List<Long> ids = mapper.projectsToIds(null);
        assertNull(ids);
    }

    @Test
    void testDepartmentsToNames() {
        Department d1 = Department.builder().name("HR").build();
        Department d2 = Department.builder().name("IT").build();
        List<String> names = mapper.departmentsToNames(List.of(d1, d2));
        assertEquals(List.of("HR", "IT"), names);
    }

    @Test
    void testDepartmentsToNames_Null() {
        List<String> names = mapper.departmentsToNames(null);
        assertNull(names);
    }

    @Test
    void testToDepartment() {
        DepartmentCommand command = DepartmentCommand.builder().name("IT").build();
        Department department = mapper.toDepartment(command);
        assertEquals("IT", department.getName());
        assertInstanceOf(Department.class, department);
    }

    @Test
    void testToDepartment_Null() {
        Department department = mapper.toDepartment(null);
        assertNull(department);
    }

    @Test
    void testToProject() {
       ProjectCommand command = ProjectCommand.builder()
               .projectCode("PJ")
               .projectName("project 1")
               .projectLead(1L)
               .projectApprover(2L)
               .description("Test Description")
               .members(List.of(1L, 2L)).build();

       Project project = mapper.toProject(command);

        assertInstanceOf(Project.class, project);
        assertEquals(project.getProjectName(), command.getProjectName());
        assertEquals(project.getProjectCode(), command.getProjectCode());
        assertEquals(project.getProjectLead(), command.getProjectLead());
        assertEquals(project.getProjectApprover(), command.getProjectApprover());
        assertEquals(project.getDescription(), command.getDescription());
    }

    @Test
    void testToProject_Null() {
        Project project = mapper.toProject(null);

        assertNull(project);
    }

    @Test
    void testMeetingTranscriptsToIds_Null() {
        List<Long> ids = mapper.meetingTranscriptsToIds(null);

        assertNull(ids);
    }
    @Test
    void testTasksToIds_Null() {
        List<Long> ids = mapper.tasksToIds(null);

        assertNull(ids);
    }
    @Test
    void testProjectToId_Null() {
        Long ids = mapper.projectToId(null);

        assertNull(ids);
    }
    @Test
    void testToCompanyDto_Null() {
        CompanyDto dto = mapper.toCompanyDto(null);

        assertNull(dto);
    }

    @Test
    void testToCommentDto_Null() {
        CommentDto dto = mapper.toCommentDto(null);

        assertNull(dto);
    }

    @Test
    void testToDepartmentDto_Null() {
        DepartmentDto dto = mapper.toDepartmentDto(null);

        assertNull(dto);
    }

    @Test
    void testToMeetingTranscriptDto_Null() {
        MeetingTranscriptDto  dto = mapper.toMeetingTranscriptDto (null);

        assertNull(dto);
    }
    @Test
    void testToCompany_Null() {
        Company company = mapper.toCompany(null);

        assertNull(company);
    }
}

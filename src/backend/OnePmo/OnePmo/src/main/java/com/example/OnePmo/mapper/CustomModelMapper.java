package com.example.OnePmo.mapper;

import com.example.OnePmo.model.command.*;
import com.example.OnePmo.model.dto.*;
import com.example.OnePmo.model.entity.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface CustomModelMapper {

    UserDto toUserDto(User user);

    List<UserDto> toUserDtoList(List<User> users);


    @Mapping(target = "id", ignore = true)
    @Mapping(target = "picture", ignore = true)
    @Mapping(target = "admin", ignore = true)
    @Mapping(target = "departmentNames", ignore = true)
    @Mapping(target = "companyId", ignore = true)
    User toUser(UserCommand userCommand);


    @Mapping(source = "comments", target = "commentIds", qualifiedByName = "commentsToIds")
    @Mapping(source = "project", target = "projectId", qualifiedByName = "projectToId")
    TaskDto toTaskDto(Task task);

    @Named("commentsToIds")
    default List<Long> commentsToIds(List<Comment> comments) {
        if (comments == null) {
            return null;
        }
        return comments.stream()
                .map(Comment::getId).collect(Collectors.toList());
    }

    @Named("projectToId")
    default Long projectToId(Project project) {
        if (project == null) {
            return null;
        }
        return project.getId();
    }

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "created", ignore = true)
    @Mapping(target = "customTaskId", ignore = true)
    @Mapping(target = "createdById", ignore = true)
    @Mapping(target = "comments", ignore = true)
    @Mapping(target = "project", ignore = true)
    Task toTask(TaskCommand taskCommand);


    @Mapping(source = "company", target = "companyId", qualifiedByName = "companyToId")
    @Mapping(source = "tasks", target = "tasks", qualifiedByName = "tasksToIds")
    @Mapping(source = "meetingTranscripts", target = "meetingTranscripts", qualifiedByName = "meetingTranscriptsToIds")
    ProjectDto toProjectDto(Project project);

    @Named("meetingTranscriptsToIds")
    default List<Long> meetingTranscriptsToIds(List<MeetingTranscript> meetingTranscripts) {
        if (meetingTranscripts == null) {
            return null;
        }
        return meetingTranscripts.stream()
                .map(MeetingTranscript::getId).collect(Collectors.toList());
    }

    @Named("tasksToIds")
    default List<Long> tasksToIds(List<Task> tasks) {
        if (tasks == null) {
            return null;
        }
        return tasks.stream()
                .map(Task::getId).collect(Collectors.toList());
    }

    @Mapping(target = "date", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "project", ignore = true)
    MeetingTranscript toMeetingtranscript(MeetingTranscriptCommand meetingTranscriptCommand);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "created", ignore = true)
    @Mapping(target = "createdById", ignore = true)
    @Mapping(target = "meetingTranscripts", ignore = true)
    @Mapping(target = "company", ignore = true)
    @Mapping(target = "tasks", ignore = true)
    @Mapping(target = "taskCounter", ignore = true)
    @Mapping(target = "isApproved", ignore = true)
    Project toProject(ProjectCommand projectCommand);

    MeetingTranscriptDto toMeetingTranscriptDto(MeetingTranscript meetingTranscript);

    @Mapping(source = "projects", target = "projectIds", qualifiedByName = "projectsToIds")
    @Mapping(source = "departments", target = "departmentNames", qualifiedByName = "departmentsToNames")
    CompanyDto toCompanyDto(Company company);

    @Named("departmentsToNames")
    default List<String> departmentsToNames(List<Department> departments) {
        if (departments == null) {
            return null;
        }
        return departments.stream()
                .map(Department::getName).collect(Collectors.toList());
    }

    @Named("projectsToIds")
    default List<Long> projectsToIds(List<Project> projects) {
        if (projects == null) {
            return null;
        }
        return projects.stream()
                .map(Project::getId).collect(Collectors.toList());
    }

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "ownerId", ignore = true)
    @Mapping(target = "departments", ignore = true)
    @Mapping(target = "projects", ignore = true)
    @Mapping(target = "members", ignore = true)
    Company toCompany(CompanyCommand companyCommand);

    @Mapping(source = "task", target = "taskId", qualifiedByName = "taskToId")
    CommentDto toCommentDto(Comment comment);


    @Named("taskToId")
    default Long taskToId(Task task) {
        return task.getId();
    }
    @Mapping(source = "company", target = "companyId", qualifiedByName = "companyToId")
    DepartmentDto toDepartmentDto(Department department);

    @Named("companyToId")
    default Long companyToId(Company company) {
        return company != null ? company.getId() : null;
    }
    //List<DepartmentDto> toDepartmentDtoList(List<Department> departments);
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "company", ignore = true)
    Department toDepartment(DepartmentCommand departmentCommand);

    //List<CommentDto> toCommentDtoList(List<Comment> comments);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "created", ignore = true)
    @Mapping(target = "task", ignore = true)
    @Mapping(target = "userId", ignore = true)
    Comment toComment(CommentCommand commentCommand);
}

package com.example.OnePmo.util;

import com.example.OnePmo.controller.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest
class SmokeTest {

    @Autowired
    private CompanyController companyController;
    @Autowired
    private ProjectController projectController;
    @Autowired
    private DepartmentController departmentController;
    @Autowired
    private TaskController taskController;
    @Autowired
    private CommentController commentController;
    @Autowired
    private MeetingTranscriptController meetingTranscriptController;

    @Test
    void contextLoads() throws Exception {
        assertThat(companyController).isNotNull();
        assertThat(projectController).isNotNull();
        assertThat(departmentController).isNotNull();
        assertThat(taskController).isNotNull();
        assertThat(commentController).isNotNull();
        assertThat(meetingTranscriptController).isNotNull();
    }
}

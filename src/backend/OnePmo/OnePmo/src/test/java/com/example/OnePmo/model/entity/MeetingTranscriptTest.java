package com.example.OnePmo.model.entity;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
public class MeetingTranscriptTest {

    @AfterEach
    void tearDown() {
    }

    @Test
    public void testMeetingTranscript_Constructor() {


        // Given a MeetingTranscript object created using constructor
        MeetingTranscript meetingTranscript = new MeetingTranscript("Title 1", "Meeting notes");

        // Then assert the values are correct

        assertThat(meetingTranscript.getContent()).isEqualTo("Meeting notes");
        assertThat(meetingTranscript.getTitle()).isEqualTo("Title 1");
    }

    @Test
    public void testMeetingTranscript_Builder() {
        LocalDate meetingDate = LocalDate.now();
        Project project = new Project();

        // Given a MeetingTranscript object created with the builder
        MeetingTranscript meetingTranscript = MeetingTranscript.builder()
                .id(1L)

                .content("Transcript content")
                .title("Title 2")
                .project(project)
                .build();

        // Then assert the values are correct
        assertThat(meetingTranscript.getId()).isEqualTo(1L);
        assertThat(meetingTranscript.getContent()).isEqualTo("Transcript content");
        assertThat(meetingTranscript.getTitle()).isEqualTo("Title 2");
        assertThat(meetingTranscript.getProject()).isEqualTo(project);
    }

    @Test
    public void testMeetingTranscript_Setters() {
        LocalDate meetingDate = LocalDate.now();
        Project project = new Project();

        // Given a MeetingTranscript object created with the no args constructor
        MeetingTranscript meetingTranscript = new MeetingTranscript();

        // When setting new values
        meetingTranscript.setId(2L);

        meetingTranscript.setContent("New content");
        meetingTranscript.setTitle("Title 3");
        meetingTranscript.setProject(project);

        // Then assert the new values are correct
        assertThat(meetingTranscript.getId()).isEqualTo(2L);
        assertThat(meetingTranscript.getContent()).isEqualTo("New content");
        assertThat(meetingTranscript.getTitle()).isEqualTo("Title 3");
        assertThat(meetingTranscript.getProject()).isEqualTo(project);
    }
}

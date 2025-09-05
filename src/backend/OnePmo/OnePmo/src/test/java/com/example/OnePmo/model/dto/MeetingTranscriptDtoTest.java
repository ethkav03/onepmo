package com.example.OnePmo.model.dto;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
public class MeetingTranscriptDtoTest {

    @AfterEach
    void tearDown() {
    }

    @Test
    public void testMeetingTranscriptDto_Builder() {
        LocalDateTime meetingDate = LocalDateTime.now();

        // Given a MeetingTranscriptDto created using the builder
        MeetingTranscriptDto meetingTranscriptDto = MeetingTranscriptDto.builder()
                .id(1L)
                .date(meetingDate)
                .content("Transcript content")
                .title("Title 1")
                .build();

        // Then assert the values are correct
        assertThat(meetingTranscriptDto.getId()).isEqualTo(1L);
        assertThat(meetingTranscriptDto.getDate()).isEqualTo(meetingDate);
        assertThat(meetingTranscriptDto.getContent()).isEqualTo("Transcript content");
        assertThat(meetingTranscriptDto.getTitle()).isEqualTo("Title 1");
    }

    @Test
    public void testMeetingTranscriptDto_Setters() {
        List<String> attendees = Arrays.asList("Alice", "Bob");
        LocalDateTime meetingDate = LocalDateTime.now();

        // Given a MeetingTranscriptDto object created with the no args constructor
        MeetingTranscriptDto meetingTranscriptDto = new MeetingTranscriptDto();

        // When setting new values
        meetingTranscriptDto.setId(2L);
        meetingTranscriptDto.setDate(meetingDate);
        meetingTranscriptDto.setContent("Updated content");
        meetingTranscriptDto.setTitle("Title 2");

        // Then assert the new values are correct
        assertThat(meetingTranscriptDto.getId()).isEqualTo(2L);
        assertThat(meetingTranscriptDto.getDate()).isEqualTo(meetingDate);
        assertThat(meetingTranscriptDto.getContent()).isEqualTo("Updated content");
        assertThat(meetingTranscriptDto.getTitle()).isEqualTo("Title 2");
    }
}


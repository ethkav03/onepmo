package com.example.OnePmo.controller;

import com.example.OnePmo.model.command.MeetingTranscriptCommand;
import com.example.OnePmo.model.dto.MeetingTranscriptDto;
import com.example.OnePmo.model.entity.MeetingTranscript;
import com.example.OnePmo.service.CustomOAuth2UserService;
import com.example.OnePmo.service.MeetingTranscriptService;
import com.example.OnePmo.dataLoaders.TestDataLoader;
import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.Authentication;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.util.List;

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class MeetingTranscriptControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @MockBean
    private CustomOAuth2UserService customOAuth2UserService;
    @MockBean
    private MeetingTranscriptService meetingTranscriptService;

    @Autowired
    private TestDataLoader dataLoader;

    @BeforeEach
    void setUp() throws JsonProcessingException {
        dataLoader.loadTranscripts();
        dataLoader.loadTranscriptCommands();
        dataLoader.loadUsers();
    }

    @AfterEach
    void tearDown() {
    }

    @Test
    @WithMockUser("testUser")
    void testGetAllMeetingTranscriptsByProject() throws Exception {
        Long projectId = dataLoader.projectA1.getId();
        Long requestsOwnerId = dataLoader.user1.getId();

        given(meetingTranscriptService.getAllMeetingTranscriptsByProject(projectId, requestsOwnerId)).willReturn(List.of());
        when(customOAuth2UserService.getAuthenticatedUserId(Mockito.any(Authentication.class))).thenReturn(requestsOwnerId);

        mockMvc.perform(get("/projects/{projectId}/transcripts", projectId))
                .andExpect(status().isOk());

        verify(meetingTranscriptService, times(1)).getAllMeetingTranscriptsByProject(projectId, requestsOwnerId);
    }

    @Test
    void testGetAllMeetingTranscriptsByProject_UnAuthorised() throws Exception {
        Long projectId = dataLoader.projectA1.getId();

        mockMvc.perform(get("/projects/{projectId}/transcripts", projectId))
                .andDo(print())
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", "http://localhost/oauth2/authorization/google"));
    }

    @Test
    @WithMockUser("testUser")
    void testGetMeetingTranscript() throws Exception {
        Long transcriptId = dataLoader.transcript1.getId();
        Long projectId = dataLoader.projectA1.getId();
        Long requestsOwnerId = dataLoader.user1.getId();

        given(meetingTranscriptService.getMeetingTranscript(transcriptId, projectId, requestsOwnerId)).willReturn(new MeetingTranscriptDto());
        when(customOAuth2UserService.getAuthenticatedUserId(Mockito.any(Authentication.class))).thenReturn(requestsOwnerId);

        mockMvc.perform(get("/projects/{projectId}/transcripts/{id}", dataLoader.projectA1.getId(), transcriptId))
                .andExpect(status().isOk());

        verify(meetingTranscriptService, times(1)).getMeetingTranscript(transcriptId, projectId, requestsOwnerId);
    }

    @Test
    void testGetMeetingTranscript_UnAuthorised() throws Exception {
        Long transcriptId = dataLoader.transcript1.getId();

        mockMvc.perform(get("/projects/{projectId}/transcripts/{id}", dataLoader.projectA1.getId(), transcriptId))
                .andDo(print())
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", "http://localhost/oauth2/authorization/google"));
    }

    @Test
    @WithMockUser("testUser")
    void testCreateMeetingTranscript() throws Exception {
        Long requestsOwnerId = dataLoader.user1.getId();
        Long projectId = dataLoader.projectA1.getId();
        String title = dataLoader.transcript1.getTitle();
        MockMultipartFile txtFile = new MockMultipartFile("file","test-transcript.txt", "text/plain", "Sample meeting content".getBytes());
        MockMultipartFile docXFile = new MockMultipartFile("file", "test-transcript.docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document", "Sample meeting content".getBytes());


        when(customOAuth2UserService.getAuthenticatedUserId(Mockito.any(Authentication.class))).thenReturn(requestsOwnerId);
        doNothing().when(meetingTranscriptService).createMeetingTranscript(txtFile, title,  projectId, requestsOwnerId);
        doNothing().when(meetingTranscriptService).createMeetingTranscript(docXFile, title,  projectId, requestsOwnerId);


        mockMvc.perform(MockMvcRequestBuilders.multipart("/projects/{projectId}/transcripts", projectId)
                        .file(txtFile)
                        .param("title", title))
                .andExpect(status().is(200));

        mockMvc.perform(MockMvcRequestBuilders.multipart("/projects/{projectId}/transcripts", projectId)
                        .file(docXFile)
                        .param("title", title))
                .andExpect(status().is(200));

        verify(meetingTranscriptService, times(1)).createMeetingTranscript(txtFile, title,  projectId, requestsOwnerId);
        verify(meetingTranscriptService, times(1)).createMeetingTranscript(docXFile, title,  projectId, requestsOwnerId);
        verify(customOAuth2UserService, times(2)).getAuthenticatedUserId(Mockito.any(Authentication.class));

    }

    @Test
    void testCreateMeetingTranscript_UnAuthorised() throws Exception {
        Long projectId = dataLoader.projectA1.getId();
        String title = dataLoader.transcript1.getTitle();
        MockMultipartFile file = new MockMultipartFile("file","test-transcript.txt", "text/plain", "Sample meeting content".getBytes());


        mockMvc.perform(MockMvcRequestBuilders.multipart("/projects/{projectId}/transcripts", projectId)
                        .file(file)
                        .param("title", title))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", "http://localhost/oauth2/authorization/google"));
    }

    @Test
    @WithMockUser("testUser")
    void testUpdateMeetingTranscript() throws Exception {
        MeetingTranscriptCommand meetingTranscriptCommand = dataLoader.transcriptCommand;
        Long requestsOwnerId = dataLoader.user1.getId();
        Long projectId = dataLoader.projectA1.getId();
        Long transcriptId = dataLoader.transcript1.getId();
        MeetingTranscript transcript = MeetingTranscript.builder()
                .id(transcriptId)
                .title(meetingTranscriptCommand.getTitle())
                .content(meetingTranscriptCommand.getContent())
                .build();

        given(meetingTranscriptService.updateMeetingTranscript(transcriptId, projectId, meetingTranscriptCommand, requestsOwnerId)).willReturn(transcript);
        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class))).thenReturn(requestsOwnerId);

        mockMvc.perform(put("/projects/{projectId}/transcripts/{id}", projectId, transcriptId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"" + meetingTranscriptCommand.getTitle() + "\", "
                                + "\"content\":\"" + meetingTranscriptCommand.getContent() + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value(transcript.getTitle()))
                .andExpect(jsonPath("$.content").value(transcript.getContent()));

        verify(customOAuth2UserService, times(1)).getAuthenticatedUserId(any(Authentication.class));
        verify(meetingTranscriptService, Mockito.times(1)).updateMeetingTranscript(transcriptId, projectId, meetingTranscriptCommand, requestsOwnerId);
    }

    @Test
    void testUpdateMeetingTranscript_UnAuthorised() throws Exception {
        MeetingTranscriptCommand meetingTranscriptCommand = dataLoader.transcriptCommand;
        Long projectId = dataLoader.projectA1.getId();
        Long transcriptId = dataLoader.transcript1.getId();

        mockMvc.perform(put("/projects/{projectId}/transcripts/{id}", projectId, transcriptId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"" + meetingTranscriptCommand.getTitle() + "\", "
                                + "\"content\":\"" + meetingTranscriptCommand.getContent() + "\"}"))
                .andDo(print())
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", "http://localhost/oauth2/authorization/google"));
    }

    @Test
    @WithMockUser("testUser")
    void testDeleteMeetingTranscript() throws Exception {
        Long transcriptId = dataLoader.transcript1.getId();
        Long projectId = dataLoader.projectA1.getId();
        Long requestsOwnerId = dataLoader.user1.getId();

        doNothing().when(meetingTranscriptService).deleteMeetingTranscript(transcriptId, projectId, requestsOwnerId);
        when(customOAuth2UserService.getAuthenticatedUserId(Mockito.any(Authentication.class)))
                .thenReturn(requestsOwnerId);

        mockMvc.perform(delete("/projects/{projectId}/transcripts/{id}", dataLoader.projectA1.getId(), transcriptId))
                .andExpect(status().isOk());

        verify(meetingTranscriptService, times(1)).deleteMeetingTranscript(transcriptId, projectId, requestsOwnerId);
    }

    @Test
    void testDeleteMeetingTranscript_UnAuthorised() throws Exception {
        Long transcriptId = dataLoader.transcript1.getId();

        mockMvc.perform(delete("/projects/{projectId}/transcripts/{id}", dataLoader.projectA1.getId(), transcriptId))
                .andDo(print())
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", "http://localhost/oauth2/authorization/google"));
    }
}



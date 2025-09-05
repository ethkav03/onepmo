
package com.example.OnePmo.integration;

import com.example.OnePmo.dataLoaders.TestDataLoader;
import com.example.OnePmo.model.command.MeetingTranscriptCommand;
import com.example.OnePmo.model.entity.MeetingSummary;
import com.example.OnePmo.model.entity.MeetingTranscript;
import com.example.OnePmo.model.entity.Project;
import com.example.OnePmo.service.CustomOAuth2UserService;
import com.example.OnePmo.service.OpenRouterService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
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

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("postgresTest")
@Transactional
public class MeetingTranscriptIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private TestDataLoader dataLoader;

    @MockBean
    private CustomOAuth2UserService customOAuth2UserService;

    @MockBean
    private OpenRouterService openRouterService;

    @BeforeEach
    void setup() throws JsonProcessingException {
        dataLoader.clearProjects();
        dataLoader.clearUsers();
        dataLoader.clearTranscripts();
        dataLoader.clearCompanies();
        dataLoader.loadCompanies();
        dataLoader.loadUsers();
        dataLoader.loadProjects();
        dataLoader.loadTranscripts();
    }

    @Test
    @WithMockUser
    void testGetAllMeetingTranscripts() throws Exception {
        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        Project project = dataLoader.projectA1;
        project.setCompany(dataLoader.company1);
        project.setMembers(Collections.singletonList(dataLoader.user1.getId()));
        project = dataLoader.saveProject(project);
        MeetingTranscript transcript1 = dataLoader.transcript1;
        MeetingTranscript transcript2 = dataLoader.transcript2;
        transcript1.setProject(project);
        transcript2.setProject(project);
        dataLoader.saveTranscript(transcript1);
        dataLoader.saveTranscript(transcript2);

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(dataLoader.user1.getId());

        mockMvc.perform(get("/projects/" + project.getId() + "/transcripts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @WithMockUser
    void testGetMeetingTranscriptById() throws Exception {
        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        Project project = dataLoader.projectA1;
        project.setCompany(dataLoader.company1);
        project.setMembers(Collections.singletonList(dataLoader.user1.getId()));
        project = dataLoader.saveProject(project);
        MeetingTranscript transcript = dataLoader.transcript1;
        transcript.setProject(project);
        transcript = dataLoader.saveTranscript(transcript);

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(dataLoader.user1.getId());

        mockMvc.perform(get("/projects/" + project.getId() + "/transcripts/" + transcript.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value(transcript.getTitle()));
    }

    @Test
    @WithMockUser
    void testCreateMeetingTranscript() throws Exception {
        dataLoader.loadTaskCommands();
        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        Project project = dataLoader.projectA1;
        project.setCompany(dataLoader.company1);
        project.setMembers(Collections.singletonList(dataLoader.user1.getId()));
        project = dataLoader.saveProject(project);

        MeetingSummary mockSummary = dataLoader.meetingSummary1;

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(dataLoader.user1.getId());

        when(openRouterService.generateText(any(String.class), any(String.class), anyDouble()))
                .thenReturn(mockSummary);

        MockMultipartFile file = new MockMultipartFile("file", "meeting.txt", "text/plain", "some content".getBytes());

        mockMvc.perform(multipart("/projects/" + project.getId() + "/transcripts")
                        .file(file)
                        .param("title", "Integration Test Meeting"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void testUpdateMeetingTranscript() throws Exception {
        dataLoader.loadTranscriptCommands();
        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        Project project = dataLoader.projectA1;
        project.setCompany(dataLoader.company1);
        project.setMembers(Collections.singletonList(dataLoader.user1.getId()));
        project = dataLoader.saveProject(project);
        MeetingTranscript transcript = dataLoader.transcript1;
        transcript.setProject(project);
        transcript = dataLoader.saveTranscript(transcript);

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(dataLoader.user1.getId());

        MeetingTranscriptCommand command = dataLoader.transcriptCommand;

        mockMvc.perform(put("/projects/" + project.getId() + "/transcripts/" + transcript.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(command)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value(command.getTitle()))
                .andExpect(jsonPath("$.content").value(command.getContent()));
    }

    @Test
    @WithMockUser
    void testDeleteMeetingTranscript() throws Exception {
        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        Project project = dataLoader.projectA1;
        project.setCompany(dataLoader.company1);
        project.setMembers(Collections.singletonList(dataLoader.user1.getId()));
        project = dataLoader.saveProject(project);
        MeetingTranscript transcript = dataLoader.transcript1;
        transcript.setProject(project);
        transcript = dataLoader.saveTranscript(transcript);

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(dataLoader.user1.getId());

        mockMvc.perform(delete("/projects/" + project.getId() + "/transcripts/" + transcript.getId()))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void testGetTranscript_NotProjectMember() throws Exception {
        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        Project project = dataLoader.projectA1;
        project.setCompany(dataLoader.company1);
        project.setMembers(Collections.emptyList());
        project = dataLoader.saveProject(project);
        MeetingTranscript transcript = dataLoader.transcript1;
        transcript.setProject(project);
        transcript = dataLoader.saveTranscript(transcript);

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(dataLoader.user1.getId());

        mockMvc.perform(get("/projects/" + project.getId() + "/transcripts/" + transcript.getId()))
                .andExpect(status().isForbidden())
                .andExpect(result -> result.getResponse().getContentAsString().contains("You are not authorised to view this MeetingTranscript."));
    }

    @Test
    @WithMockUser
    void testCreateTranscript_SummariserReturnsNull() throws Exception {
        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        Project project = dataLoader.projectA1;
        project.setCompany(dataLoader.company1);
        project.setMembers(Collections.singletonList(dataLoader.user1.getId()));
        project = dataLoader.saveProject(project);

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(dataLoader.user1.getId());

        // API failure
        when(openRouterService.generateText(any(String.class), any(String.class), anyDouble()))
                .thenReturn(null);

        MockMultipartFile file = new MockMultipartFile("file", "meeting.txt", "text/plain", "some content".getBytes());

        mockMvc.perform(multipart("/projects/" + project.getId() + "/transcripts")
                        .file(file)
                        .param("title", "Failing ApI"))
                .andExpect(status().is5xxServerError())
                .andExpect(result -> result.getResponse().getContentAsString().contains("Summariser returned a null result."));
    }

    @Test
    @WithMockUser
    void testGetTranscript_NotFound() throws Exception {
        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        Project project = dataLoader.projectA1;
        project.setCompany(dataLoader.company1);
        project.setMembers(Collections.singletonList(dataLoader.user1.getId()));

        Long id = 999L;

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(dataLoader.user1.getId());

        mockMvc.perform(get("/projects/" + project.getId() + "/transcripts/" + id))
                .andExpect(status().isNotFound())
                .andExpect(result -> result.getResponse().getContentAsString().contains("MeetingTranscript with ID" + id + "not found"));
    }

    @Test
    @WithMockUser
    void testUpdateTranscript_NotFound() throws Exception {
        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        Project project = dataLoader.projectA1;
        project.setCompany(dataLoader.company1);
        project.setMembers(Collections.singletonList(dataLoader.user1.getId()));
        project = dataLoader.saveProject(project);
        Long id = 999L;

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(dataLoader.user1.getId());

        MeetingTranscriptCommand command = new MeetingTranscriptCommand();
        command.setTitle("Nonexistent");
        command.setContent("Should fail");

        mockMvc.perform(put("/projects/" + project.getId() + "/transcripts/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(command)))
                .andExpect(status().isNotFound())
                .andExpect(result -> result.getResponse().getContentAsString().contains("MeetingTranscript with ID" + id + "not found"));

    }

    @Test
    @WithMockUser
    void testDeleteTranscript_NotFound() throws Exception {
        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        Project project = dataLoader.projectA1;
        project.setCompany(dataLoader.company1);
        project.setMembers(Collections.singletonList(dataLoader.user1.getId()));
        project = dataLoader.saveProject(project);
        Long id = 999L;

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(dataLoader.user1.getId());

        mockMvc.perform(delete("/projects/" + project.getId() + "/transcripts/" + id))
                .andExpect(status().isNotFound())
                .andExpect(result -> result.getResponse().getContentAsString().contains("MeetingTranscript with ID" + id + "not found"));
    }

    @Test
    @WithMockUser
    void testUpdateTranscript_NotMember() throws Exception {
        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        Project project = dataLoader.projectA1;
        project.setCompany(dataLoader.company1);
        project.setMembers(Collections.emptyList());
        project = dataLoader.saveProject(project);
        MeetingTranscript transcript = dataLoader.transcript1;
        transcript.setProject(project);
        transcript = dataLoader.saveTranscript(transcript);

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(dataLoader.user1.getId());

        MeetingTranscriptCommand command = new MeetingTranscriptCommand();
        command.setTitle("Update");
        command.setContent("You shouldn't see this");

        mockMvc.perform(put("/projects/" + project.getId() + "/transcripts/" + transcript.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(command)))
                .andExpect(status().isForbidden())
                .andExpect(result -> result.getResponse().getContentAsString().contains("You are not authorised to update this transcript."));
    }

    @Test
    @WithMockUser
    void testGetMeetingTranscriptById_ProjectNotFound() throws Exception {
        dataLoader.saveCompanies();
        dataLoader.saveUsers();
        Long projectId = 999L;
        Project project = dataLoader.projectA1;
        project.setCompany(dataLoader.company1);
        project.setMembers(Collections.singletonList(dataLoader.user1.getId()));
        project = dataLoader.saveProject(project);
        MeetingTranscript transcript = dataLoader.transcript1;
        transcript.setProject(project);
        transcript = dataLoader.saveTranscript(transcript);

        when(customOAuth2UserService.getAuthenticatedUserId(any(Authentication.class)))
                .thenReturn(dataLoader.user1.getId());

        mockMvc.perform(get("/projects/" + projectId + "/transcripts/" + transcript.getId()))
                .andExpect(status().isNotFound())
                .andExpect(result -> result.getResponse().getContentAsString().contains("Project with ID " + projectId + " not found"));
    }

}

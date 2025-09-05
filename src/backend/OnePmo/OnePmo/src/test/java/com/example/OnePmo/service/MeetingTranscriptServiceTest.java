package com.example.OnePmo.service;

import com.example.OnePmo.dao.MeetingTranscriptRepository;
import com.example.OnePmo.dao.ProjectRepository;
import com.example.OnePmo.mapper.CustomModelMapper;
import com.example.OnePmo.model.command.MeetingTranscriptCommand;
import com.example.OnePmo.model.dto.MeetingTranscriptDto;
import com.example.OnePmo.model.entity.MeetingSummary;
import com.example.OnePmo.model.entity.MeetingTranscript;
import com.example.OnePmo.model.entity.Project;
import com.example.OnePmo.dataLoaders.TestDataLoader;
import com.example.OnePmo.utils.FileUtils;
import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.ActiveProfiles;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class MeetingTranscriptServiceTest {

    @MockBean
    private MeetingTranscriptRepository meetingTranscriptRepository;

    @MockBean
    private ProjectRepository projectRepository;
    @MockBean
    private OpenRouterService openRouterService;
    @MockBean
    private FileUtils fileUtils;

    @Autowired
    private CustomModelMapper mapper;

    @Autowired
    private TestDataLoader dataLoader;

    @Autowired
    private MeetingTranscriptService meetingTranscriptService;

    @BeforeEach
    void setUp() throws JsonProcessingException {
        dataLoader.loadProjects();
        dataLoader.loadTranscripts();
        dataLoader.loadTranscriptCommands();
        dataLoader.loadUsers();
    }

    @AfterEach
    void tearDown() {
    }


    @Test
    void testCreateMeetingTranscript() throws IOException, InterruptedException {
        Long requestId = dataLoader.user1.getId();
        Long projectId = dataLoader.projectA1.getId();
        Project project = dataLoader.projectA1;
        String model = "mistralai/mistral-small-3.1-24b-instruct:free";
        project.setMembers(List.of(requestId));
        MeetingTranscript transcript = dataLoader.transcript1;
        MeetingSummary summary = dataLoader.meetingSummary1;
        transcript.setProject(dataLoader.projectA1);
        MockMultipartFile file = new MockMultipartFile("file","test-transcript.txt", "text/plain", "Sample meeting content".getBytes());

        given(projectRepository.findById(projectId)).willReturn(Optional.of(project));
        given(fileUtils.extractTextFromFile(file)).willReturn(transcript.getContent());
        given(openRouterService.generateText(model ,transcript.getContent(), 0.3)).willReturn(summary);
        given(meetingTranscriptRepository.save(any(MeetingTranscript.class))).willReturn(transcript);

        meetingTranscriptService.createMeetingTranscript(file, transcript.getTitle(), projectId, requestId);

        verify(projectRepository, times(1)).findById(projectId);
        verify(fileUtils, times(1)).extractTextFromFile(file);
        verify(openRouterService, times(1)).generateText(model ,transcript.getContent(), 0.3);
        verify(meetingTranscriptRepository, times(1)).save(any(MeetingTranscript.class));
    }

    @Test
    void testCreateMeetingTranscript_NullSummary() throws IOException, InterruptedException {
        Long requestId = dataLoader.user1.getId();
        Long projectId = dataLoader.projectA1.getId();
        Project project = dataLoader.projectA1;
        String model = "mistralai/mistral-small-3.1-24b-instruct:free";
        project.setMembers(List.of(requestId));
        MeetingTranscript transcript = dataLoader.transcript1;
        transcript.setProject(dataLoader.projectA1);
        MockMultipartFile file = new MockMultipartFile("file","test-transcript.txt", "text/plain", "Sample meeting content".getBytes());

        given(projectRepository.findById(projectId)).willReturn(Optional.of(project));
        given(fileUtils.extractTextFromFile(file)).willReturn(transcript.getContent());
        given(openRouterService.generateText(model ,transcript.getContent(), 0.3)).willReturn(null);

        IOException exception = assertThrows(IOException.class, () ->
                meetingTranscriptService.createMeetingTranscript(file, transcript.getTitle(), projectId, requestId)
        );

        assertEquals("Summariser returned a null result.", exception.getMessage());

        verify(projectRepository, times(1)).findById(projectId);
        verify(fileUtils, times(1)).extractTextFromFile(file);
        verify(openRouterService, times(1)).generateText(model ,transcript.getContent(), 0.3);
    }

    @Test
    void testCreateMeetingTranscript_NotAMember() {
        Long requestId = dataLoader.user1.getId();
        Long projectId = dataLoader.projectA1.getId();
        Project project = dataLoader.projectA1;
        project.setMembers(List.of());
        MeetingTranscript transcript = dataLoader.transcript1;
        MockMultipartFile file = new MockMultipartFile("file","test-transcript.txt", "text/plain", "Sample meeting content".getBytes());

        given(projectRepository.findById(projectId)).willReturn(Optional.of(project));

        AccessDeniedException exception = assertThrows(AccessDeniedException.class,
                () ->  meetingTranscriptService.createMeetingTranscript(file, transcript.getTitle(), projectId, requestId));
        assertEquals("You are not authorised to create this MeetingTranscript.", exception.getMessage());


        verify(projectRepository, times(1)).findById(projectId);
    }

    @Test
    void testCreateMeetingTranscript_ProjectNotFound() {
        Long invalidProjectId = 999L;
        Long requestId = dataLoader.user1.getId();
        MeetingTranscript transcript = dataLoader.transcript1;
        MockMultipartFile file = new MockMultipartFile("file","test-transcript.txt", "text/plain", "Sample meeting content".getBytes());


        given(projectRepository.findById(invalidProjectId)).willReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> meetingTranscriptService.createMeetingTranscript(file, transcript.getTitle(), invalidProjectId, requestId));
    }

    @Test
    void testGetMeetingTranscript() {
        Long transcriptId = dataLoader.transcript1.getId();
        Long projectId = dataLoader.projectA1.getId();
        Long requestId = dataLoader.user1.getId();
        dataLoader.projectA1.setMembers(List.of(requestId));

        given(projectRepository.findById(projectId)).willReturn(Optional.of(dataLoader.projectA1));
        given(meetingTranscriptRepository.findById(transcriptId)).willReturn(Optional.of(dataLoader.transcript1));

        MeetingTranscriptDto result = meetingTranscriptService.getMeetingTranscript(transcriptId, projectId, requestId);

        assertThat(result).isNotNull().isEqualTo(mapper.toMeetingTranscriptDto(dataLoader.transcript1));
        verify(projectRepository, times(1)).findById(projectId);
        verify(meetingTranscriptRepository, times(1)).findById(transcriptId);
    }

    @Test
    void testGetMeetingTranscript_NotAProjectMember() {
        Long transcriptId = dataLoader.transcript1.getId();
        Long projectId = dataLoader.projectA1.getId();
        Long requestId = dataLoader.user3.getId();
        dataLoader.projectA1.setMembers(List.of(dataLoader.user1.getId()));

        given(projectRepository.findById(projectId)).willReturn(Optional.of(dataLoader.projectA1));


        AccessDeniedException exception = assertThrows(AccessDeniedException.class,
                () -> meetingTranscriptService.getMeetingTranscript(transcriptId, projectId, requestId));
        assertEquals("You are not authorised to view this MeetingTranscript.", exception.getMessage());

        verify(projectRepository, times(1)).findById(projectId);

    }

    @Test
    void testGetMeetingTranscript_NotFound() {
        Long invalidTranscriptId = 999L;
        Long projectId = dataLoader.projectA1.getId();
        Long requestId = dataLoader.user1.getId();
        dataLoader.projectA1.setMembers(List.of(requestId));

        given(projectRepository.findById(projectId)).willReturn(Optional.of(dataLoader.projectA1));
        given(meetingTranscriptRepository.findById(invalidTranscriptId)).willReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> meetingTranscriptService.getMeetingTranscript(invalidTranscriptId, projectId, requestId));
        verify(projectRepository, times(1)).findById(projectId);

    }

    @Test
    void testGetAllMeetingTranscriptsByProject() {
        Long projectId = dataLoader.projectA1.getId();
        Long requestId = dataLoader.user1.getId();
        dataLoader.projectA1.setMembers(List.of(requestId));

        given(projectRepository.findById(projectId)).willReturn(Optional.of(dataLoader.projectA1));
        given(meetingTranscriptRepository.findByProjectId(projectId)).willReturn(Optional.of(Collections.singletonList(dataLoader.transcript1)));

        List<MeetingTranscriptDto> result = meetingTranscriptService.getAllMeetingTranscriptsByProject(projectId, requestId);

        assertThat(result).hasSize(1).contains(mapper.toMeetingTranscriptDto(dataLoader.transcript1));
        verify(projectRepository, times(1)).findById(projectId);
        verify(meetingTranscriptRepository, times(1)).findByProjectId(projectId);
    }
    @Test
    void testGetAllMeetingTranscriptsByProject_NotAProjectMember() {
        Long projectId = dataLoader.projectA1.getId();
        Long requestId = dataLoader.user3.getId();
        dataLoader.projectA1.setMembers(List.of(dataLoader.user1.getId()));

        given(projectRepository.findById(projectId)).willReturn(Optional.of(dataLoader.projectA1));

        AccessDeniedException exception = assertThrows(AccessDeniedException.class,
                () -> meetingTranscriptService.getAllMeetingTranscriptsByProject(projectId, requestId));
        assertEquals("You are not authorised to view this MeetingTranscript.", exception.getMessage());

        verify(projectRepository, times(1)).findById(projectId);

    }

    @Test
    void testUpdateMeetingTranscript() {
        Long transcriptId = dataLoader.transcript1.getId();
        Long requestId =  dataLoader.user1.getId();
        Project project = dataLoader.projectA2;
        project.setMembers(List.of(requestId));
        MeetingTranscript meetingTranscript = dataLoader.transcript1;
        MeetingTranscriptCommand meetingTranscriptCommand = dataLoader.transcriptCommand;

        given(meetingTranscriptRepository.findById(transcriptId)).willReturn(Optional.of(meetingTranscript));
        given(projectRepository.findById(project.getId())).willReturn(Optional.of(project));

        meetingTranscript.setTitle(meetingTranscriptCommand.getTitle());
        meetingTranscript.setContent(meetingTranscriptCommand.getContent());

        given(meetingTranscriptRepository.save(meetingTranscript)).willReturn(meetingTranscript);

        meetingTranscriptService.updateMeetingTranscript(transcriptId, project.getId(), meetingTranscriptCommand, requestId);

        verify(projectRepository, times(1)).findById(project.getId());
        verify(meetingTranscriptRepository, times(1)).findById(transcriptId);
        verify(meetingTranscriptRepository, times(1)).save(meetingTranscript);
    }

    @Test
    void testUpdateMeetingTranscript_NotAMember() {
        Long transcriptId = dataLoader.transcript1.getId();
        Long requestId =  dataLoader.user1.getId();
        Project project = dataLoader.projectA2;
        project.setMembers(List.of());
        MeetingTranscriptCommand meetingTranscriptCommand = dataLoader.transcriptCommand;

        given(projectRepository.findById(project.getId())).willReturn(Optional.of(project));

        AccessDeniedException exception = assertThrows(AccessDeniedException.class,
                () -> meetingTranscriptService.updateMeetingTranscript(transcriptId, project.getId(), meetingTranscriptCommand, requestId));
        assertEquals("You are not authorised to update this transcript.", exception.getMessage());


        verify(projectRepository, times(1)).findById(project.getId());
    }

    @Test
    void testDeleteMeetingTranscript() {
        Long transcriptId = dataLoader.transcript1.getId();
        Long requestId =  dataLoader.user1.getId();
        Project project = dataLoader.projectA2;
        project.setMembers(List.of(requestId));

        given(meetingTranscriptRepository.existsById(transcriptId)).willReturn(true);
        given(projectRepository.findById(project.getId())).willReturn(Optional.of(project));

        meetingTranscriptService.deleteMeetingTranscript(transcriptId, project.getId(), requestId);

        verify(projectRepository, times(1)).findById(project.getId());
        verify(meetingTranscriptRepository, times(1)).existsById(transcriptId);
        verify(meetingTranscriptRepository, times(1)).deleteById(transcriptId);
    }

    @Test
    void testDeleteMeetingTranscript_NotAMember() {
        Long transcriptId = dataLoader.transcript1.getId();
        Long requestId =  dataLoader.user1.getId();
        Project project = dataLoader.projectA2;
        project.setMembers(List.of());

        given(projectRepository.findById(project.getId())).willReturn(Optional.of(project));

        AccessDeniedException exception = assertThrows(AccessDeniedException.class,
                () -> meetingTranscriptService.deleteMeetingTranscript(transcriptId, project.getId(), requestId));
        assertEquals("You are not authorised to delete this transcript.", exception.getMessage());


        verify(projectRepository, times(1)).findById(project.getId());
    }

    @Test
    void testDeleteMeetingTranscript_NotFound() {
        Long invalidTranscriptId = 999L;
        Long requestId = dataLoader.user1.getId();
        Long projectId = dataLoader.projectA1.getId();

        given(meetingTranscriptRepository.existsById(invalidTranscriptId)).willReturn(false);

        assertThrows(EntityNotFoundException.class, () -> meetingTranscriptService.deleteMeetingTranscript(invalidTranscriptId, projectId, requestId));
    }
}


package com.example.OnePmo.service;

import com.example.OnePmo.dao.MeetingTranscriptRepository;
import com.example.OnePmo.dao.ProjectRepository;
import com.example.OnePmo.mapper.CustomModelMapper;
import com.example.OnePmo.model.command.MeetingTranscriptCommand;
import com.example.OnePmo.model.dto.MeetingTranscriptDto;
import com.example.OnePmo.model.entity.MeetingSummary;
import com.example.OnePmo.model.entity.MeetingTranscript;
import com.example.OnePmo.model.entity.Project;
import com.example.OnePmo.utils.FileUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MeetingTranscriptService {

    @Autowired
    private  MeetingTranscriptRepository meetingTranscriptRepository;
    @Autowired
    private  ProjectRepository projectRepository;
    @Autowired
    private  CustomModelMapper mapper;
    @Autowired
    private OpenRouterService openRouterService;
    @Autowired
    private FileUtils fileUtils;

    public MeetingTranscriptDto getMeetingTranscript(Long id, Long projectId, Long requestId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new EntityNotFoundException("Project with ID " + projectId + " not found"));

        if (!project.getMembers().contains(requestId)) {
            throw new AccessDeniedException("You are not authorised to view this MeetingTranscript.");
        }

        MeetingTranscript transcript = meetingTranscriptRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("MeetingTranscript with ID " + id + " not found"));
        return mapper.toMeetingTranscriptDto(transcript);
    }

    public List<MeetingTranscriptDto> getAllMeetingTranscriptsByProject(Long projectId, Long requestId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new EntityNotFoundException("Project with ID " + projectId + " not found"));

        if (!project.getMembers().contains(requestId)) {
            throw new AccessDeniedException("You are not authorised to view this MeetingTranscript.");
        }

        return meetingTranscriptRepository.findByProjectId(projectId)
                .orElseThrow(() -> new EntityNotFoundException("No transcrpts found for Project ID: " + projectId))
                .stream()
                .map(mapper::toMeetingTranscriptDto)
                .collect(Collectors.toList());
    }

    public void createMeetingTranscript(MultipartFile file, String title, Long projectId, Long requestId) throws IOException, InterruptedException {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new EntityNotFoundException("Project with ID " + projectId + " not found"));

        if (!project.getMembers().contains(requestId)) {
            throw new AccessDeniedException("You are not authorised to create this MeetingTranscript.");
        }

        String extractedText = fileUtils.extractTextFromFile(file);
        MeetingSummary summary  = openRouterService.generateText(
                    "mistralai/mistral-small-3.1-24b-instruct:free",
                    extractedText,
                    0.3
            );


        if (summary != null) {
            String summaryJson = new ObjectMapper().writeValueAsString(summary);
            MeetingTranscript transcript = new MeetingTranscript(title, summaryJson);
            transcript.setProject(project);
            meetingTranscriptRepository.save(transcript);
        } else {
            throw new IOException("Summariser returned a null result.");
        }
    }


    public MeetingTranscript updateMeetingTranscript(Long id, Long projectId, MeetingTranscriptCommand meetingTranscriptCommand, Long requestId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new EntityNotFoundException("Project with ID " + id + " not found"));

        if (!project.getMembers().contains(requestId)) {
            throw new AccessDeniedException("You are not authorised to update this transcript.");
        }
        MeetingTranscript meetingTranscript = meetingTranscriptRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("MeetingTranscript with ID " + id + " not found"));

        // add authentication
        meetingTranscript.setTitle(meetingTranscriptCommand.getTitle());
        meetingTranscript.setContent(meetingTranscriptCommand.getContent());

        return meetingTranscriptRepository.save(meetingTranscript);
    }

    public void deleteMeetingTranscript(Long id, Long projectId, Long requestId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new EntityNotFoundException("Project with ID " + id + " not found"));

        if (!project.getMembers().contains(requestId)) {
            throw new AccessDeniedException("You are not authorised to delete this transcript.");
        }
        if (!meetingTranscriptRepository.existsById(id)) {
            throw new EntityNotFoundException("MeetingTranscript with ID " + id + " not found");
        }
        meetingTranscriptRepository.deleteById(id);
    }
}


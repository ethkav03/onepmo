package com.example.OnePmo.controller;

import com.example.OnePmo.model.command.MeetingTranscriptCommand;
import com.example.OnePmo.model.dto.MeetingTranscriptDto;
import com.example.OnePmo.model.entity.MeetingTranscript;
import com.example.OnePmo.service.CustomOAuth2UserService;
import com.example.OnePmo.service.MeetingTranscriptService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class MeetingTranscriptController {

    @Autowired
    private MeetingTranscriptService meetingTranscriptService;
    @Autowired
    private CustomOAuth2UserService customOAuth2UserService;

    @GetMapping("/projects/{projectId}/transcripts")
    public List<MeetingTranscriptDto> getAllMeetingTranscriptsByProject(Authentication authentication, @PathVariable Long projectId) {
        Long requestId = customOAuth2UserService.getAuthenticatedUserId(authentication);
        return meetingTranscriptService.getAllMeetingTranscriptsByProject(projectId, requestId);
    }

    @GetMapping("/projects/{projectId}/transcripts/{id}")
    public MeetingTranscriptDto getMeetingTranscript(Authentication authentication, @PathVariable Long projectId, @PathVariable Long id) {
        Long requestId = customOAuth2UserService.getAuthenticatedUserId(authentication);
        return meetingTranscriptService.getMeetingTranscript(id, projectId, requestId);
    }

    @PostMapping("/projects/{projectId}/transcripts")
    public void createMeetingTranscript(Authentication authentication, @PathVariable Long projectId, @RequestParam("file") MultipartFile file, @RequestParam("title") String title) throws IOException, InterruptedException {
        Long requestId = customOAuth2UserService.getAuthenticatedUserId(authentication);
        meetingTranscriptService.createMeetingTranscript(file, title, projectId, requestId);
    }

    @PutMapping("/projects/{projectId}/transcripts/{id}")
    public MeetingTranscript updateMeetingTranscript(Authentication authentication, @PathVariable Long id, @PathVariable Long projectId, @RequestBody MeetingTranscriptCommand meetingTranscriptCommand) {
        Long requestId = customOAuth2UserService.getAuthenticatedUserId(authentication);
        return meetingTranscriptService.updateMeetingTranscript(id, projectId, meetingTranscriptCommand, requestId);
    }
    @DeleteMapping("/projects/{projectId}/transcripts/{id}")
    public void deleteMeetingTranscript(Authentication authentication, @PathVariable Long id, @PathVariable Long projectId) {
        Long requestId = customOAuth2UserService.getAuthenticatedUserId(authentication);
        meetingTranscriptService.deleteMeetingTranscript(id, projectId, requestId);
    }
}

package com.example.OnePmo.controller;

import com.example.OnePmo.service.CustomOAuth2UserService;
import com.example.OnePmo.service.GoogleCalendarService;
import com.google.api.services.calendar.model.Event;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.List;
import java.util.Map;

@RestController
public class CalendarController {

    @Autowired
    private CustomOAuth2UserService customOAuth2UserService;
    @Autowired
    private GoogleCalendarService googleCalendarService;

    @PostMapping("/calendar/meeting")
    public String createEvent(@RequestBody Map<String, Object> eventDetails, Authentication authentication, HttpServletRequest request) {
        String accessToken = customOAuth2UserService.getAccessToken(authentication);
        return googleCalendarService.createEvent(eventDetails, accessToken);
    }

    @PostMapping("/calendar/meeting/suggest")
    public Object suggestMeeting(@RequestBody Map<String, Object> meetingDetails, Authentication authentication, HttpServletRequest request) {
        String accessToken = customOAuth2UserService.getAccessToken(authentication);
        return googleCalendarService.suggestMeeting(meetingDetails, accessToken);
    }
}


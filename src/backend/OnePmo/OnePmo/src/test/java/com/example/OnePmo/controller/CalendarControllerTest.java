package com.example.OnePmo.controller;

import com.example.OnePmo.service.CustomOAuth2UserService;
import com.example.OnePmo.service.GoogleCalendarService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CalendarController.class)
@ActiveProfiles("test")
public class CalendarControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CustomOAuth2UserService customOAuth2UserService;

    @MockBean
    private GoogleCalendarService googleCalendarService;

    @Test
    @WithMockUser("testUser")
    void testCreateEvent() throws Exception {
        String mockAccessToken = "AccessToken";
        String expectedResponse = "Created Event";

        when(customOAuth2UserService.getAccessToken(any())).thenReturn(mockAccessToken);
        when(googleCalendarService.createEvent(any(Map.class), eq(mockAccessToken))).thenReturn(expectedResponse);

        mockMvc.perform(post("/calendar/meeting")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"summary\":\"Team Meeting\"}"))
                .andExpect(status().isOk())
                .andExpect(content().string(expectedResponse));

        verify(customOAuth2UserService, times(1)).getAccessToken(any(Authentication.class));
        verify(googleCalendarService, times(1)).createEvent(any(Map.class), eq(mockAccessToken));
    }

    @Test
    @WithMockUser("testUser")
    void testSuggestMeeting() throws Exception {
        String mockAccessToken = "AccessToken";
        String expectedSuggestion = "{\"suggestion\":\"10 AM Monday\"}";

        when(customOAuth2UserService.getAccessToken(any())).thenReturn(mockAccessToken);
        when(googleCalendarService.suggestMeeting(any(Map.class), Mockito.eq(mockAccessToken)))
                .thenReturn(expectedSuggestion);

        mockMvc.perform(post("/calendar/meeting/suggest")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"attendees\":\"JohnDoe@gmail.com\"}"))
                .andExpect(status().isOk())
                .andExpect(content().string(expectedSuggestion));
    }

}


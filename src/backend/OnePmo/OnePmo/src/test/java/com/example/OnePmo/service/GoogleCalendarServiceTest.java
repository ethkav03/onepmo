package com.example.OnePmo.service;

import com.example.OnePmo.utils.GoogleCalendarUtils;
import com.google.api.services.calendar.Calendar;
import com.google.api.services.calendar.model.Event;
import com.google.api.services.calendar.model.FreeBusyCalendar;
import com.google.api.services.calendar.model.FreeBusyRequest;
import com.google.api.services.calendar.model.FreeBusyResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.time.LocalDate;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class GoogleCalendarServiceTest {

    @InjectMocks
    private GoogleCalendarService googleCalendarService;

    @Mock
    private Calendar mockCalendar;

    @Mock
    private Calendar.Freebusy mockFreebusy;

    @Mock
    private Calendar.Freebusy.Query mockQuery;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testSuggestMeeting() throws Exception {
        try (MockedStatic<GoogleCalendarUtils> utilities = mockStatic(GoogleCalendarUtils.class)) {

            // Mock creating a Google calendar
            when(mockCalendar.freebusy()).thenReturn(mockFreebusy);
            when(mockFreebusy.query(any(FreeBusyRequest.class))).thenReturn(mockQuery);

            // Mock freeBusy API response
            FreeBusyCalendar freeBusyCalendar = new FreeBusyCalendar();
            freeBusyCalendar.setBusy(List.of());
            FreeBusyResponse response = new FreeBusyResponse();
            response.setCalendars(Map.of("user1@gmail.com", freeBusyCalendar));

            when(mockQuery.execute()).thenReturn(response);

            when(GoogleCalendarUtils.getBusyTimesForEmail(any(), anyString(), anyString(), anyString(), anyString()))
                    .thenReturn(new ArrayList<>());

            when(GoogleCalendarUtils.initialize_empty_dict(any(), any(), anyInt(), any()))
                    .thenReturn(new TreeMap<>(Map.of(
                            "09:00", new HashMap<>(Map.of(
                                    "startTime", "09:00",
                                    "unavailableEmails", new ArrayList<>())))));

            when(GoogleCalendarUtils.getBusySlots(any(), any(), anyInt()))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            when(GoogleCalendarUtils.findAvailableSlots(any(), any()))
                    .thenReturn(new ArrayList<>(List.of(Map.of(
                            "startTime", "09:00",
                            "availableEmails", List.of("user1@gmail.com")))));

            when(GoogleCalendarUtils.getMaxAttendees(any(), any()))
                    .thenReturn(1);

            when(GoogleCalendarUtils.filterSlots(any(), anyInt()))
                    .thenReturn(List.of(Map.of(
                            "date", LocalDate.of(2025, 5, 2),
                            "slots", List.of(Map.of("startTime", "09:00")))));

            Map<String, Object> meetingDetails = new HashMap<>();
            meetingDetails.put("attendees", List.of("user1@gmail.com"));
            meetingDetails.put("startDate", "2025-05-02");
            meetingDetails.put("endDate", "2025-05-02");
            meetingDetails.put("startTime", "09:00");
            meetingDetails.put("endTime", "17:00");
            meetingDetails.put("duration", 30);
            meetingDetails.put("includeWeekends", true);
            meetingDetails.put("creatorEmail", "creator@gmail.com");

            // Mock createGoogleCalendar
            GoogleCalendarService spyService = spy(googleCalendarService);
            doReturn(mockCalendar).when(spyService).createGoogleCalendar(anyString());

            Object result = spyService.suggestMeeting(meetingDetails, "access-token");


            assertThat(result).isInstanceOf(List.class);
            List<?> resultList = (List<?>) result;
            assertThat(resultList).isNotEmpty();

            verify(mockCalendar).freebusy();
            verify(mockFreebusy).query(any(FreeBusyRequest.class));
            verify(mockQuery).execute();
        }
    }

    @Test
    void suggestMeeting_shouldHandleExceptionGracefully() throws Exception {
        // Use spy to force createGoogleCalendar to throw an error
        GoogleCalendarService spyService = spy(googleCalendarService);

        // Simulate an exception thrown
        doThrow(new IOException("Simulated failure")).when(spyService).createGoogleCalendar(anyString());

        // Prepare meeting details
        Map<String, Object> meetingDetails = new HashMap<>();
        meetingDetails.put("attendees", List.of("user1@gmail.com"));
        meetingDetails.put("startDate", "2025-05-02");
        meetingDetails.put("endDate", "2025-05-02");
        meetingDetails.put("startTime", "09:00");
        meetingDetails.put("endTime", "17:00");
        meetingDetails.put("duration", 30);
        meetingDetails.put("includeWeekends", true);
        meetingDetails.put("creatorEmail", "creator@gmail.com");

        Object result = spyService.suggestMeeting(meetingDetails, "dummy-access-token");

        assertThat(result).isInstanceOf(String.class);
        assertThat((String) result).contains("Error suggesting meeting: Simulated failure");
    }

    @Test
    void createEvent_shouldReturnSuccessMessage() throws Exception {
        // Use spy to mock API requests
        GoogleCalendarService spyService = spy(googleCalendarService);

        Calendar mockCalendar = mock(Calendar.class);
        Calendar.Events mockEvents = mock(Calendar.Events.class);
        Calendar.Events.Insert mockInsert = mock(Calendar.Events.Insert.class);

        // Mock the Google Calendar interactions
        when(spyService.createGoogleCalendar(anyString())).thenReturn(mockCalendar);
        when(mockCalendar.events()).thenReturn(mockEvents);
        when(mockEvents.insert(eq("primary"), any(Event.class))).thenReturn(mockInsert);
        when(mockInsert.execute()).thenReturn(new Event().setHtmlLink("http://mock-event-link"));

        // Create event details
        Map<String, Object> eventDetails = new HashMap<>();
        eventDetails.put("title", "Project Meeting");
        eventDetails.put("description", "Discuss project milestones");
        eventDetails.put("location", "Zoom");
        eventDetails.put("start", "2025-05-01T09:00:00");
        eventDetails.put("end", "2025-05-01T10:00:00");
        eventDetails.put("timeZone", "UTC");
        eventDetails.put("attendees", List.of("user1@gmail.com", "user2@gmail.com"));

        String response = spyService.createEvent(eventDetails, "dummy-access-token");

        assertThat(response).contains("Event created successfully: http://mock-event-link");
        verify(spyService).createGoogleCalendar(anyString());
        verify(mockCalendar.events()).insert(eq("primary"), any(Event.class));
    }


}

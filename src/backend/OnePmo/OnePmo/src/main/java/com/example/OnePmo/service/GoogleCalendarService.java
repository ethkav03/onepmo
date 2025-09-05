package com.example.OnePmo.service;

import com.example.OnePmo.utils.GoogleCalendarUtils;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.calendar.Calendar;
import com.google.api.services.calendar.model.*;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;


@Service
public class GoogleCalendarService {

    private static final JsonFactory JSON_FACTORY = GsonFactory.getDefaultInstance();
    private static final int HOUR_OFFSET = 1;
    private static final int DAY_OFFSET = 1;
    private static final int DATE_SUBSTRING_START = 0;
    private static final int DATE_SUBSTRING_END = 10;
    private static final int TIME_SUBSTRING_START = 11;
    private static final int TIME_SUBSTRING_END = 16;

    public Calendar createGoogleCalendar(String accessToken) throws GeneralSecurityException, IOException {
        return new Calendar.Builder(
                GoogleNetHttpTransport.newTrustedTransport(),
                JSON_FACTORY,
                request -> request.getHeaders().setAuthorization("Bearer " + accessToken)
        ).setApplicationName("OnePmo").build();
    }


    // Create an event in the user's Google Calendar.
    public String createEvent(Map<String, Object> eventDetails, String accessToken) {
        try {
            Calendar googleCalendar = createGoogleCalendar(accessToken);


            // Extract the event details
            String summary = (String) eventDetails.get("title");
            String description = (String) eventDetails.get("description");
            String location = (String) eventDetails.get("location");
            String startString = (String) eventDetails.get("start");
            String endString = (String) eventDetails.get("end");
            String timeZone = (String) eventDetails.get("timeZone");
            List<String> attendeesEmails = (List<String>) eventDetails.get("attendees");

            String startDate = startString.substring(DATE_SUBSTRING_START, DATE_SUBSTRING_END);
            String endDate = endString.substring(DATE_SUBSTRING_START, DATE_SUBSTRING_END);

            String startTime = LocalTime.parse(startString.substring(TIME_SUBSTRING_START, TIME_SUBSTRING_END)).minusHours(HOUR_OFFSET).toString();
            String endTime = LocalTime.parse(endString.substring(TIME_SUBSTRING_START, TIME_SUBSTRING_END)).minusHours(HOUR_OFFSET).toString();

            String startDateTime = startDate + "T" + startTime + ":00+00:00";
            String endDateTime = endDate + "T" + endTime + ":00+00:00";

            // Build the event
            Event event = new Event()
                    .setSummary(summary)
                    .setDescription(description)
                    .setLocation(location);

            // Set start and end times
            EventDateTime start = new EventDateTime()
                    .setDateTime(new com.google.api.client.util.DateTime(startDateTime))
                    .setTimeZone(timeZone);
            EventDateTime end = new EventDateTime()
                .setDateTime(new com.google.api.client.util.DateTime(endDateTime))
                .setTimeZone(timeZone);
            event.setStart(start);
            event.setEnd(end);

            // Convert the strings to Attendee objects
            if (attendeesEmails != null) {
                List<EventAttendee> attendees = new ArrayList<>();
                for (String email : attendeesEmails) {
                    attendees.add(new EventAttendee().setEmail(email));
                }
                event.setAttendees(attendees);
            }

            // Insert event into the calendar
            Event createdEvent = googleCalendar.events().insert("primary", event).execute();
            return "Event created successfully: " + createdEvent.getHtmlLink();
        } catch (IOException | GeneralSecurityException e) {
            return "Error creating event: " + e.getMessage();
        }
    }

    // Function to suggests a meeting time based on the availability of multiple users.
    public Object suggestMeeting(Map<String, Object> meetingDetails, String accessToken) {
        try {
            Calendar googleCalendar = createGoogleCalendar(accessToken);

            // Extract the meeting details
            List<String> attendeesEmails = (List<String>) meetingDetails.get("attendees");
            LocalDate startDate = LocalDate.parse((String) meetingDetails.get("startDate"));
            LocalDate endDate = LocalDate.parse((String) meetingDetails.get("endDate"));
            String startTime = (String) meetingDetails.get("startTime");
            String endTime = (String) meetingDetails.get("endTime");
            int meetingDurationMinutes = (int) meetingDetails.get("duration");
            Boolean includeWeekends = (Boolean) meetingDetails.get("includeWeekends");
            String meetingCreatorEmail = (String) meetingDetails.get("creatorEmail");

            long start = System.currentTimeMillis();

            List<Map<String, Object>> availableSlots = new ArrayList<>();
            for (LocalDate currentDate = startDate; currentDate.isBefore(endDate.plusDays(DAY_OFFSET)); currentDate = currentDate.plusDays(DAY_OFFSET)) {
                if (!includeWeekends && GoogleCalendarUtils.isWeekend(currentDate)) {
                    continue;
                }


                List<TimePeriod> creatorBusyTimes = GoogleCalendarUtils.getBusyTimesForEmail(googleCalendar, meetingCreatorEmail, currentDate.toString(), startTime, endTime);
                // Build time slots excluding the meeting creator's unavailable slots
                TreeMap<String, Object> dict = GoogleCalendarUtils.initialize_empty_dict(LocalTime.parse(startTime), LocalTime.parse(endTime), meetingDurationMinutes, creatorBusyTimes);

                if (dict.isEmpty()) {
                    continue;
                }

                FreeBusyRequest freeBusyRequest = new FreeBusyRequest()
                .setTimeMin(new com.google.api.client.util.DateTime(currentDate + "T" + LocalTime.parse(startTime).minusHours(HOUR_OFFSET).toString() + ":00+00:00"))
                .setTimeMax(new com.google.api.client.util.DateTime(currentDate + "T" + LocalTime.parse(endTime).plusHours(HOUR_OFFSET).toString() + ":00+00:00"))
                .setItems(attendeesEmails.stream()
                    .map(email -> new FreeBusyRequestItem().setId(email))
                    .toList()); // All attendees added to the query

                // Fetch busy times of each attendee
                Calendar.Freebusy.Query freeBusyQuery = googleCalendar.freebusy().query(freeBusyRequest);
                FreeBusyResponse response = freeBusyQuery.execute();
                Map<String, List<TimePeriod>> busyTimes = new HashMap<>();
                response.getCalendars().forEach((email, calendarInfo) -> busyTimes.put(email, calendarInfo.getBusy()));

                dict = GoogleCalendarUtils.getBusySlots(dict, busyTimes, meetingDurationMinutes);

                for (Map.Entry<String, Object> date: dict.entrySet()) {
                    System.out.println(date);
                }

                ArrayList<Object> slots = GoogleCalendarUtils.findAvailableSlots(dict, attendeesEmails);

                if (!slots.isEmpty()) {
                    availableSlots.add(Map.of("date", currentDate, "slots", slots));
                }
            }

            int maxAttendees = GoogleCalendarUtils.getMaxAttendees(availableSlots, attendeesEmails);

            List<Map<String, Object>> filteredSlots = GoogleCalendarUtils.filterSlots(availableSlots, maxAttendees);

            long end = System.currentTimeMillis();

            System.out.println("No. of Members: " + attendeesEmails.size());
            System.out.println("Time taken: " + (end - start) + " ms");

            return filteredSlots;
        } catch (IOException | GeneralSecurityException e) {
            return "Error suggesting meeting: " + e.getMessage();
        }
    }
}

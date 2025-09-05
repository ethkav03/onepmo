package com.example.OnePmo.util;

import com.example.OnePmo.utils.GoogleCalendarUtils;
import com.google.api.client.util.DateTime;
import com.google.api.services.calendar.Calendar;
import com.google.api.services.calendar.model.FreeBusyCalendar;
import com.google.api.services.calendar.model.FreeBusyRequest;
import com.google.api.services.calendar.model.FreeBusyResponse;
import com.google.api.services.calendar.model.TimePeriod;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

import static com.example.OnePmo.utils.GoogleCalendarUtils.getBusySlots;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;



class GoogleCalendarUtilsTest {

    private Calendar calendar;
    private Calendar.Freebusy freebusy;
    private Calendar.Freebusy.Query query;

    @Test
    void isWeekend_shouldReturnTrueForSaturdayAndSunday() {
        assertTrue(GoogleCalendarUtils.isWeekend(LocalDate.of(2025, 5, 3))); // Saturday
        assertTrue(GoogleCalendarUtils.isWeekend(LocalDate.of(2025, 5, 4))); // Sunday
    }

    @Test
    void isWeekend_shouldReturnFalseForWeekday() {
        assertFalse(GoogleCalendarUtils.isWeekend(LocalDate.of(2025, 5, 5))); // Monday
        assertFalse(GoogleCalendarUtils.isWeekend(LocalDate.of(2025, 5, 9))); // Friday
    }


    @Test
    void testEmailInverse() {
        List<String> busy = List.of("busyEmail@gmail.com");
        List<String> all = List.of("busyEmail@gmail.com", "freeEmail@gmail.com");

        List<String> result = GoogleCalendarUtils.emailInverse(busy, all);

        assertThat(result).containsExactly("freeEmail@gmail.com");
    }
    @Test
    void testEmailInverse_NoUsersAvailable() {
        List<String> busy = List.of("busyEmail1@gmail.com", "busyEmail2@gmail.com");
        List<String> all = List.of("busyEmail1@gmail.com", "busyEmail2@gmail.com");

        List<String> result = GoogleCalendarUtils.emailInverse(busy, all);

        assertThat(result).isEmpty();
    }

    @Test
    void testInitializeEmptyDict_NoBusyTimes() {
        LocalTime startTime = LocalTime.of(9, 0);
        LocalTime endTime = LocalTime.of(11, 0);
        int meetingDurationMinutes = 30;
        List<TimePeriod> busyTimes = new ArrayList<>();

        TreeMap<String, Object> result = GoogleCalendarUtils.initialize_empty_dict(startTime, endTime, meetingDurationMinutes, busyTimes);

        assertThat(result).isNotNull();
        assertThat(result.keySet()).containsExactly("09:00", "09:15", "09:30", "09:45", "10:00", "10:15", "10:30");
    }

    @Test
    void testInitializeEmptyDict_WithBusyTimes() {
        LocalTime startTime = LocalTime.of(9, 0);
        LocalTime endTime = LocalTime.of(11, 0);
        int meetingDurationMinutes = 30;

        List<TimePeriod> busyTimes = new ArrayList<>();
        busyTimes.add(new TimePeriod()
                .setStart(new DateTime("2025-05-02T08:30:00-04:00"))
                .setEnd(new DateTime("2025-05-02T09:00:00-04:00")));

        TreeMap<String, Object> result = GoogleCalendarUtils.initialize_empty_dict(startTime, endTime, meetingDurationMinutes, busyTimes);

        assertThat(result.keySet()).containsExactly("09:00", "10:00", "10:15", "10:30");
        assertThat(result).doesNotContainKey("09:15");
        assertThat(result).doesNotContainKey("09:30");
        assertThat(result).doesNotContainKey("09:45");
        assertThat(result).doesNotContainKey("10:45");
    }

    @Test
    void testGetBusyTimesForEmail() throws Exception {
        calendar = mock(Calendar.class);
        freebusy = mock(Calendar.Freebusy.class);
        query = mock(Calendar.Freebusy.Query.class);

        String userEmail = "user1@gmail.com";
        String date = "2025-05-02";
        String startOfDay = "09:00";
        String endOfDay = "17:00";

        TimePeriod busyPeriod1 = new TimePeriod()
                .setStart(new com.google.api.client.util.DateTime(date + "T08:30:00.000Z"))
                .setEnd(new com.google.api.client.util.DateTime(date + "T09:00:00.000Z"));

        TimePeriod busyPeriod2 = new TimePeriod()
                .setStart(new com.google.api.client.util.DateTime(date + "T11:00:00.000Z"))
                .setEnd(new com.google.api.client.util.DateTime(date + "T12:00:00.000Z"));

        FreeBusyCalendar freeBusyCalendar = new FreeBusyCalendar();
        freeBusyCalendar.setBusy(List.of(busyPeriod1, busyPeriod2));

        FreeBusyResponse response = new FreeBusyResponse();
        response.setCalendars(
                java.util.Map.of(userEmail, freeBusyCalendar)
        );

        when(calendar.freebusy()).thenReturn(freebusy);
        when(freebusy.query(any(FreeBusyRequest.class))).thenReturn(query);
        when(query.execute()).thenReturn(response);


        List<TimePeriod> result = GoogleCalendarUtils.getBusyTimesForEmail(calendar, userEmail, date, startOfDay, endOfDay);


        assertThat(result).hasSize(2);
        assertThat(result.get(0).getStart().toStringRfc3339()).isEqualTo(date + "T08:30:00.000Z");
        assertThat(result.get(0).getEnd().toStringRfc3339()).isEqualTo(date + "T09:00:00.000Z");
        assertThat(result.get(1).getStart().toStringRfc3339()).isEqualTo(date + "T11:00:00.000Z");
        assertThat(result.get(1).getEnd().toStringRfc3339()).isEqualTo(date + "T12:00:00.000Z");

        verify(calendar).freebusy();
        verify(freebusy).query(any(FreeBusyRequest.class));
        verify(query).execute();
    }

    @Test
    void testFindAvailableSlots() {
        TreeMap<String, Object> dict = new TreeMap<>();

        Map<String, Object> slot1 = new HashMap<>();
        slot1.put("startTime", "09:00");
        slot1.put("endTime", "09:30");
        slot1.put("unavailableEmails", new ArrayList<>(List.of("user1@gmail.com")));

        Map<String, Object> slot2 = new HashMap<>();
        slot2.put("startTime", "09:30");
        slot2.put("endTime", "10:00");
        slot2.put("unavailableEmails", new ArrayList<>(List.of("user3@gmail.com")));

        dict.put("09:00", slot1);
        dict.put("09:30", slot2);

        List<String> attendees = List.of("user1@gmail.com", "user2@gmail.com", "user3@gmail.com", "user4@gmail.com");

        ArrayList<Object> availableSlots = GoogleCalendarUtils.findAvailableSlots(dict, attendees);

        Map<String, Object> firstAvailableSlot = (Map<String, Object>) availableSlots.get(0);
        Map<String, Object> secondAvailableSlot = (Map<String, Object>) availableSlots.get(1);

        assertThat(availableSlots).hasSize(2);
        assertThat((List<String>) firstAvailableSlot.get("availableEmails")).containsExactlyInAnyOrder("user2@gmail.com", "user3@gmail.com", "user4@gmail.com");
        assertThat((List<String>) secondAvailableSlot.get("availableEmails")).containsExactlyInAnyOrder("user1@gmail.com", "user2@gmail.com", "user4@gmail.com");
    }

    @Test
    void testFindAvailableSlots_WithEveryoneFree() {
        TreeMap<String, Object> dict = new TreeMap<>();

        Map<String, Object> slot = new HashMap<>();
        slot.put("startTime", "09:00");
        slot.put("endTime", "09:30");
        slot.put("unavailableEmails", new ArrayList<>()); // Everyone is free at this time

        dict.put("09:00", slot);

        List<String> attendees = List.of("user1@gmail.com", "user2@gmail.com");

        ArrayList<Object> availableSlots = GoogleCalendarUtils.findAvailableSlots(dict, attendees);

        Map<String, Object> firstAvailableSlot = (Map<String, Object>) availableSlots.get(0);

        assertThat(availableSlots).hasSize(1);
        assertThat((List<String>) firstAvailableSlot.get("availableEmails")).containsExactlyInAnyOrder("user1@gmail.com", "user2@gmail.com");
    }

    @Test
    void testFindAvailableSlots_WithEveryoneBusy() {
        TreeMap<String, Object> dict = new TreeMap<>();

        Map<String, Object> slot1 = new HashMap<>();
        slot1.put("startTime", "10:00");
        slot1.put("endTime", "10:30");
        slot1.put("unavailableEmails", new ArrayList<>(List.of("user1@gmail.com", "user2@gmail.com")));

        Map<String, Object> slot2 = new HashMap<>();
        slot2.put("startTime", "12:00");
        slot2.put("endTime", "12:30");
        slot2.put("unavailableEmails", new ArrayList<>(List.of("user1@gmail.com", "user2@gmail.com")));

        dict.put("10:00", slot1);
        dict.put("12:00", slot2);

        List<String> attendees = List.of("user1@gmail.com", "user2@gmail.com");

        ArrayList<Object> availableSlots = GoogleCalendarUtils.findAvailableSlots(dict, attendees);

        Map<String, Object> firstAvailableSlot = (Map<String, Object>) availableSlots.get(0);
        Map<String, Object> secondAvailableSlot = (Map<String, Object>) availableSlots.get(1);

        assertThat(availableSlots).hasSize(2);
        assertThat((List<String>) firstAvailableSlot.get("availableEmails")).isEmpty();
        assertThat((List<String>) secondAvailableSlot.get("availableEmails")).isEmpty();
    }

    @Test
    void testGetMaxAttendees() {
        List<Map<String, Object>> availableSlots = new ArrayList<>();

        Map<String, Object> day = new HashMap<>();
        ArrayList<Object> slots = new ArrayList<>();

        HashMap<String, Object> slot1 = new HashMap<>();
        slot1.put("availableEmails", new ArrayList<>(List.of("user1@gmail.com")));

        HashMap<String, Object> slot2 = new HashMap<>();
        slot2.put("availableEmails", new ArrayList<>(List.of("user1@gmail.com", "user2@gmail.com")));

        slots.add(slot1);
        slots.add(slot2);

        day.put("slots", slots);
        availableSlots.add(day);

        List<String> attendees = List.of("user1@gmail.com", "user2@gmail.com", "user3@gmail.com");

        int result = GoogleCalendarUtils.getMaxAttendees(availableSlots, attendees);

        assertThat(result).isEqualTo(2);
    }

    @Test
    void testGetMaxAttendees_WithAllAttendeesAvailable() {
        List<Map<String, Object>> availableSlots = new ArrayList<>();

        Map<String, Object> day = new HashMap<>();
        ArrayList<Object> slots = new ArrayList<>();

        HashMap<String, Object> slot1 = new HashMap<>();
        slot1.put("availableEmails", new ArrayList<>(List.of("user1@gmail.com", "user2@gmail.com")));

        HashMap<String, Object> slot2 = new HashMap<>();
        slot2.put("availableEmails", new ArrayList<>(List.of("user1@gmail.com")));

        slots.add(slot1);
        slots.add(slot2);
        day.put("slots", slots);
        availableSlots.add(day);

        List<String> attendees = List.of("user1@gmail.com", "user2@gmail.com");

        int result = GoogleCalendarUtils.getMaxAttendees(availableSlots, attendees);

        assertThat(result).isEqualTo(2);
    }

    @Test
    void testGetMaxAttendees_WithNoAttendeesAvailable() {
        List<Map<String, Object>> availableSlots = new ArrayList<>();

        Map<String, Object> day = new HashMap<>();
        ArrayList<Object> slots = new ArrayList<>();

        HashMap<String, Object> slot1 = new HashMap<>();
        slot1.put("availableEmails", new ArrayList<>());

        HashMap<String, Object> slot2 = new HashMap<>();
        slot2.put("availableEmails", new ArrayList<>());

        slots.add(slot1);
        slots.add(slot2);
        day.put("slots", slots);
        availableSlots.add(day);

        List<String> attendees = List.of("user1@gmail.com", "user2@gmail.com");

        int result = GoogleCalendarUtils.getMaxAttendees(availableSlots, attendees);

        assertThat(result).isZero();
    }

    @Test
    void testGetMaxAttendees_NoAvailableSlots() {
        List<Map<String, Object>> availableSlots = new ArrayList<>();

        Map<String, Object> day = new HashMap<>();
        day.put("slots", new ArrayList<>()); // Empty slots
        availableSlots.add(day);

        List<String> attendees = List.of("user1@gmail.com");

        int result = GoogleCalendarUtils.getMaxAttendees(availableSlots, attendees);

        assertThat(result).isZero();
    }

    @Test
    void testGetMaxAttendees_MultipleDays() {
        List<Map<String, Object>> availableSlots = new ArrayList<>();

        // Day 1
        Map<String, Object> day1 = new HashMap<>();
        ArrayList<Object> slotsDay1 = new ArrayList<>();

        HashMap<String, Object> slot1 = new HashMap<>();
        slot1.put("availableEmails", new ArrayList<>(List.of("user1@gmail.com")));

        slotsDay1.add(slot1);
        day1.put("slots", slotsDay1);
        availableSlots.add(day1);

        // Day 2
        Map<String, Object> day2 = new HashMap<>();
        ArrayList<Object> slotsDay2 = new ArrayList<>();

        HashMap<String, Object> slot2 = new HashMap<>();
        slot2.put("availableEmails", new ArrayList<>(List.of("user1@gmail.com", "user2@gmail.com", "user3@gmail.com")));

        slotsDay2.add(slot2);
        day2.put("slots", slotsDay2);
        availableSlots.add(day2);

        List<String> attendees = List.of("user1@gmail.com", "user2@gmail.com", "user3@gmail.com");

        int result = GoogleCalendarUtils.getMaxAttendees(availableSlots, attendees);

        assertThat(result).isEqualTo(3);
    }

    @Test
    void testFilterSlots() {
        int maxAttendees = 2;
        List<Map<String, Object>> availableSlots = new ArrayList<>();

        Map<String, Object> day = new HashMap<>();
        ArrayList<Object> slots = new ArrayList<>();

        Map<String, Object> slot1 = new HashMap<>();
        slot1.put("startTime", "09:00");
        slot1.put("endTime", "09:30");
        slot1.put("unavailableEmails", new ArrayList<>());
        slot1.put("availableEmails", List.of("user1@gmail.com", "user2@gmail.com"));
        slot1.put("date", "2025-05-02");

        Map<String, Object> slot2 = new HashMap<>();
        slot2.put("startTime", "09:30");
        slot2.put("endTime", "10:00");
        slot2.put("unavailableEmails", new ArrayList<>());
        slot2.put("availableEmails", List.of("user1@gmail.com"));
        slot2.put("date", "2025-05-02");

        Map<String, Object> slot3 = new HashMap<>();
        slot3.put("startTime", "10:00");
        slot3.put("endTime", "10:30");
        slot3.put("unavailableEmails", new ArrayList<>());
        slot3.put("availableEmails", List.of("user1@gmail.com", "user2@gmail.com"));
        slot3.put("date", "2025-05-02");

        slots.add(slot1);
        slots.add(slot2);
        slots.add(slot3);

        day.put("date", "2025-05-02");
        day.put("slots", slots);
        availableSlots.add(day);


        List<Map<String, Object>> result = GoogleCalendarUtils.filterSlots(availableSlots, maxAttendees);

        assertThat(result).hasSize(1);
        assertThat(result.get(0)).containsEntry("date", "2025-05-02");
        List<Map<String, Object>> filteredSlots = (List<Map<String, Object>>) result.get(0).get("slots");

        assertThat(filteredSlots).hasSize(2);
        assertThat(filteredSlots.get(0)).containsEntry("startTime", "09:00");
        assertThat(filteredSlots.get(0)).containsEntry("endTime", "09:30");
        assertThat(filteredSlots.get(0)).containsEntry("date", "2025-05-02");
        assertThat(filteredSlots.get(1)).containsEntry("startTime", "10:00");
        assertThat(filteredSlots.get(1)).containsEntry("endTime", "10:30");
        assertThat(filteredSlots.get(1)).containsEntry("date", "2025-05-02");
    }

    @Test
    void testFilterSlots_NoMatchingSlots() {
        int maxAttendees = 2; // Looking for 2 attendees but only 1 is available

        List<Map<String, Object>> availableSlots = new ArrayList<>();

        Map<String, Object> day = new HashMap<>();
        ArrayList<Object> slots = new ArrayList<>();

        Map<String, Object> slot1 = new HashMap<>();
        slot1.put("startTime", "09:00");
        slot1.put("endTime", "09:30");
        slot1.put("unavailableEmails", new ArrayList<>());
        slot1.put("availableEmails", List.of("user1@gmail.com"));
        slot1.put("date", "2025-05-02");

        slots.add(slot1);

        day.put("date", "2025-05-02");
        day.put("slots", slots);
        availableSlots.add(day);

        List<Map<String, Object>> result = GoogleCalendarUtils.filterSlots(availableSlots, maxAttendees);

        assertThat(result).isEmpty();
    }

    @Test
    void testGetBusySlots_UserIsBusy() {
        TreeMap<String, Object> dict = new TreeMap<>();

        HashMap<String, Object> slot1 = new HashMap<>();
        slot1.put("startTime", "09:00");
        slot1.put("endTime", "09:30");
        slot1.put("unavailableEmails", new ArrayList<>());

        HashMap<String, Object> slot2 = new HashMap<>();
        slot2.put("startTime", "09:30");
        slot2.put("endTime", "10:00");
        slot2.put("unavailableEmails", new ArrayList<>());


        dict.put("09:00", slot1);
        dict.put("09:30",slot2);

        Map<String, List<TimePeriod>> busyTimes = new HashMap<>();
        busyTimes.put("user1@gmail.com", List.of(
                new TimePeriod()
                        .setStart(new DateTime("2025-05-02T08:30:00-04:00"))
                        .setEnd(new DateTime("2025-05-02T09:00:00-04:00"))));

        TreeMap<String, Object> result = getBusySlots(dict, busyTimes, 30);

        assertThat(result).isNotNull();
        HashMap<String, Object> busySlot1 = (HashMap<String, Object>) result.get("09:00");
        HashMap<String, Object> busySlot2 = (HashMap<String, Object>) result.get("09:30");

        assertThat((List<String>) busySlot1.get("unavailableEmails")).isEmpty();
        assertThat((List<String>) busySlot2.get("unavailableEmails")).containsExactly("user1@gmail.com");
    }

    @Test
    void testGetBusySlots_NoOnesBusy() {
        TreeMap<String, Object> dict = new TreeMap<>();

        HashMap<String, Object> slot1 = new HashMap<>();
        slot1.put("startTime", "09:00");
        slot1.put("endTime", "09:30");
        slot1.put("unavailableEmails", new ArrayList<>());

        HashMap<String, Object> slot2 = new HashMap<>();
        slot2.put("startTime", "09:30");
        slot2.put("endTime", "10:00");
        slot2.put("unavailableEmails", new ArrayList<>());


        dict.put("09:00", slot1);
        dict.put("09:30",slot2);

        Map<String, List<TimePeriod>> busyTimes = new HashMap<>();
        busyTimes.put("user1@gmail.com", new ArrayList<>());

        TreeMap<String, Object> result = getBusySlots(dict, busyTimes, 30);

        assertThat(result).isNotNull();
        HashMap<String, Object> busySlot1 = (HashMap<String, Object>) result.get("09:00");
        HashMap<String, Object> busySlot2 = (HashMap<String, Object>) result.get("09:30");

        assertThat((List<String>) busySlot1.get("unavailableEmails")).isEmpty();
        assertThat((List<String>) busySlot2.get("unavailableEmails")).isEmpty();
    }

    @Test
    void testGetBusySlots_SlotStartsAfterBusyTime() {
        TreeMap<String, Object> dict = new TreeMap<>();

        HashMap<String, Object> slot1 = new HashMap<>();
        slot1.put("startTime", "10:00");
        slot1.put("endTime", "10:30");
        slot1.put("unavailableEmails", new ArrayList<>());

        dict.put("10:00",slot1);

        Map<String, List<TimePeriod>> busyTimes = new HashMap<>();
        busyTimes.put("user2@gmail.com", new ArrayList<>(List.of( // make it mutable!
                new TimePeriod()
                        .setStart(new DateTime("2025-05-02T08:30:00-04:00"))
                        .setEnd(new DateTime("2025-05-02T09:00:00-04:00")))));

        TreeMap<String, Object> result = getBusySlots(dict, busyTimes, 30);

        HashMap<String, Object> slot = (HashMap<String, Object>) result.get("10:00");

        assertThat((List<String>) slot.get("unavailableEmails")).isEmpty();
    }

    @Test
    void testGetBusySlots_SlotEndsBeforeBusyTime() {
        TreeMap<String, Object> dict = new TreeMap<>();

        HashMap<String, Object> slot1 = new HashMap<>();
        slot1.put("startTime", "10:00");
        slot1.put("endTime", "10:30");
        slot1.put("unavailableEmails", new ArrayList<>());

        dict.put("10:00",slot1);

        Map<String, List<TimePeriod>> busyTimes = new HashMap<>();
        busyTimes.put("user2@gmail.com", new ArrayList<>(List.of(
                new TimePeriod()
                        .setStart(new DateTime("2025-05-02T09:30:00-04:00"))
                        .setEnd(new DateTime("2025-05-02T10:00:00-04:00")))));

        TreeMap<String, Object> result = getBusySlots(dict, busyTimes, 30);

        HashMap<String, Object> slot = (HashMap<String, Object>) result.get("10:00");

        assertThat((List<String>) slot.get("unavailableEmails")).isEmpty();
    }

}

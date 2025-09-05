package com.example.OnePmo.utils;

import com.google.api.services.calendar.Calendar;
import com.google.api.services.calendar.model.FreeBusyRequest;
import com.google.api.services.calendar.model.FreeBusyRequestItem;
import com.google.api.services.calendar.model.FreeBusyResponse;
import com.google.api.services.calendar.model.TimePeriod;

import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

public class GoogleCalendarUtils {
    private static final int CALENDAR_BLOCK_SIZE = 15;
    private static final int HOUR_OFFSET = 1;

    // Prevent accidental instantiation of the class
    private GoogleCalendarUtils() {
    }

    public static Boolean isWeekend(LocalDate date) {
        DayOfWeek dayOfWeek = date.getDayOfWeek();
        return dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY;
    }

    public static TreeMap<String, Object> initialize_empty_dict(LocalTime startTime, LocalTime endTime, int meetingDurationMinutes, List<TimePeriod> creatorBusyTimes) {
        // Use a TreeMap to maintain the ordering of the times
        TreeMap<String, Object> dict = new TreeMap<>();

        for (LocalTime time = startTime; time.plusMinutes(meetingDurationMinutes).isBefore(endTime) || time.plusMinutes(meetingDurationMinutes).equals(endTime); time = time.plusMinutes(CALENDAR_BLOCK_SIZE)) {
            boolean isCreatorBusy = false;
            LocalTime slotEnd = time.plusMinutes(meetingDurationMinutes);

            Iterator<TimePeriod> iterator = creatorBusyTimes.iterator();
            while (iterator.hasNext()) {
                TimePeriod busyPeriod = iterator.next();

                LocalTime busyStart = LocalTime.parse(busyPeriod.getStart().toString().substring(11, 16)).plusHours(HOUR_OFFSET);
                LocalTime busyEnd = LocalTime.parse(busyPeriod.getEnd().toString().substring(11, 16)).plusHours(HOUR_OFFSET);

                // Checks if the busy period needs to be iterated over anymore
                if (busyEnd.isBefore(time)) {
                    iterator.remove();
                    continue;
                }

                if (time.isBefore(busyEnd) && slotEnd.isAfter(busyStart)) {
                    isCreatorBusy = true;
                    break;
                }
            }

            if (!isCreatorBusy) {
                HashMap<String, Object> value = new HashMap<>();
                value.put("startTime", time.toString());
                value.put("endTime", time.plusMinutes(meetingDurationMinutes).toString());
                value.put("unavailableEmails", new ArrayList<String>());
                dict.put(time.toString(), value);
            }
        }

        return dict;
    }

    public static ArrayList<Object> findAvailableSlots(TreeMap<String, Object> dict, List<String> attendeesEmails) {
        ArrayList<Object> availableSlots = new ArrayList<>();
        for (Map.Entry<String, Object> entry : dict.entrySet()) {
            Map<String, Object> timeSlot = (Map<String, Object>) entry.getValue();

            ArrayList<String> unavailableEmails = (ArrayList<String>) timeSlot.get("unavailableEmails");

            ArrayList<String> availableEmails = emailInverse(unavailableEmails, attendeesEmails);
            timeSlot.put("availableEmails", availableEmails);

            availableSlots.add(timeSlot);
        }
        return availableSlots;
    }

    public static ArrayList<String> emailInverse(List<String> emails, List<String> attendeesEmails) {
        Set<String> busyEmails = new HashSet<>(emails);
        ArrayList<String> inverseEmails = new ArrayList<>();
        for (String email : attendeesEmails) {
            if (!busyEmails.contains(email)) {
                inverseEmails.add(email);
            }
        }
        return inverseEmails;
    }

    public static int getMaxAttendees(List<Map<String, Object>> availableSlots, List<String> attendeesEmails) {
        int totalEmails = attendeesEmails.size();
        int maxAttendees = 0;

        outerLoop:
        for (Map<String, Object> date : availableSlots) {
            for (Object slot : (ArrayList<Object>) date.get("slots")) {
                HashMap<String, Object> slotMap = (HashMap<String, Object>) slot;
                ArrayList<String> emails = (ArrayList<String>) slotMap.get("availableEmails");
                int availableEmailsCount = emails.size();

                if (availableEmailsCount > maxAttendees) {
                    maxAttendees = availableEmailsCount;
                }
                if (maxAttendees == totalEmails) {
                    break outerLoop;
                }
            }
        }

        return maxAttendees;
    }

    public static List<Map<String, Object>> filterSlots (List<Map<String, Object>> availableSlots, int maxAttendees) {
        List<Map<String, Object>> filteredSlots = new ArrayList<>();

        for (Map<String, Object> date : availableSlots) {
            List<Map<String, Object>> slots = new ArrayList<>();
            for (Object slot : (List<Object>) date.get("slots")) {
                HashMap<String, Object> slotMap = (HashMap<String, Object>) slot;
                List<String> emails = (List<String>) slotMap.get("availableEmails");
                if (emails.size() == maxAttendees) {
                    slots.add(slotMap);
                }
            }
            if (!slots.isEmpty()) {
                filteredSlots.add(Map.of("date", date.get("date"), "slots", slots));
            }
        }

        return filteredSlots;
    }

    public static List<TimePeriod> getBusyTimesForEmail(Calendar calendar, String email, String date, String startTime, String endTime) throws IOException {
        FreeBusyRequest request = new FreeBusyRequest()
                .setTimeMin(new com.google.api.client.util.DateTime(date + "T" + LocalTime.parse(startTime).minusHours(HOUR_OFFSET) + ":00+00:00"))
                .setTimeMax(new com.google.api.client.util.DateTime(date + "T" + LocalTime.parse(endTime).plusHours(HOUR_OFFSET) + ":00+00:00"))
                .setItems(List.of(new FreeBusyRequestItem().setId(email)));

        FreeBusyResponse response = calendar.freebusy().query(request).execute();
        return response.getCalendars().get(email).getBusy();
    }

    public static TreeMap<String, Object> getBusySlots(TreeMap<String, Object> dict, Map<String, List<TimePeriod>> busyTimes, int meetingDurationMinutes) {
        // Extract each attendee's busy times
        for (Map.Entry<String, List<TimePeriod>> entry : busyTimes.entrySet()) {
            String attendeeEmail = entry.getKey();
            List<TimePeriod> attendeeBusyPeriods = entry.getValue();

            // Loop through all the available times a meeting can be set
            for (Map.Entry<String, Object> dictEntry : dict.entrySet()) {
                HashMap<String, Object> slot = (HashMap<String, Object>) dictEntry.getValue();
                LocalTime slotStart = LocalTime.parse((String) slot.get("startTime"));
                LocalTime slotEnd = slotStart.plusMinutes(meetingDurationMinutes);

                boolean isBusy = false;
                // Use iterator to reduce time spent looping through old busy times
                Iterator<TimePeriod> iterator = attendeeBusyPeriods.iterator();
                while (iterator.hasNext()) {
                    TimePeriod busyTime = iterator.next();
                    LocalTime busyStart = LocalTime.parse(busyTime.getStart().toString().substring(11, 16)).plusHours(HOUR_OFFSET);
                    LocalTime busyEnd = LocalTime.parse(busyTime.getEnd().toString().substring(11, 16)).plusHours(HOUR_OFFSET);

                    // Remove old busy periods
                    if (busyEnd.isBefore(slotStart)) {
                        iterator.remove();
                        continue;
                    }

                    // Check if the attendee is busy during the available times
                    if (slotStart.isBefore(busyEnd) && slotEnd.isAfter(busyStart)) {
                        isBusy = true;
                        break;
                    }
                }

                if (isBusy) {
                    ArrayList<String> unavailableEmails = (ArrayList<String>) slot.get("unavailableEmails");
                    unavailableEmails.add(attendeeEmail);
                    slot.put("unavailableEmails", unavailableEmails);
                }
            }
        }
        return dict;
    }
}

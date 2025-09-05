package com.example.OnePmo.dataLoaders;
import com.google.api.client.util.DateTime;
import com.google.api.services.calendar.model.TimePeriod;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TestGoogleDataLoader {

    // Map where each key is a user identifier and the value is that user’s busy schedule.
    public static final Map<String, List<TimePeriod>> busyTimes = new HashMap<>();

    public void loadBusyTimes() {
        // User 1 
        List<TimePeriod> user1 = new ArrayList<>();
        // Sunday, March 30, 2025: Two busy periods.
        user1.add(new TimePeriod()
                .setStart(new DateTime("2025-03-30T09:00:00-04:00"))
                .setEnd(new DateTime("2025-03-30T10:00:00-04:00")));

        user1.add(new TimePeriod()
                .setStart(new DateTime("2025-03-30T13:00:00-04:00"))
                .setEnd(new DateTime("2025-03-30T14:00:00-04:00")));

        // Monday, March 31, 2025: One busy period.
        user1.add(new TimePeriod()
                .setStart(new DateTime("2025-03-31T10:00:00-04:00"))
                .setEnd(new DateTime("2025-03-31T11:30:00-04:00")));

        // Tuesday, April 1, 2025: Two busy periods.
        user1.add(new TimePeriod()
                .setStart(new DateTime("2025-04-01T08:00:00-04:00"))
                .setEnd(new DateTime("2025-04-01T09:00:00-04:00")));

        user1.add(new TimePeriod()
                .setStart(new DateTime("2025-04-01T15:00:00-04:00"))
                .setEnd(new DateTime("2025-04-01T16:00:00-04:00")));

        // Wednesday, April 2, 2025: Three busy periods.
        user1.add(new TimePeriod()
                .setStart(new DateTime("2025-04-02T09:30:00-04:00"))
                .setEnd(new DateTime("2025-04-02T10:30:00-04:00")));

        user1.add(new TimePeriod()
                .setStart(new DateTime("2025-04-02T12:00:00-04:00"))
                .setEnd(new DateTime("2025-04-02T13:00:00-04:00")));

        user1.add(new TimePeriod()
                .setStart(new DateTime("2025-04-02T15:00:00-04:00"))
                .setEnd(new DateTime("2025-04-02T16:00:00-04:00")));

        // Thursday, April 3, 2025: Two busy periods.
        user1.add(new TimePeriod()
                .setStart(new DateTime("2025-04-03T11:00:00-04:00"))
                .setEnd(new DateTime("2025-04-03T12:00:00-04:00")));

        user1.add(new TimePeriod()
                .setStart(new DateTime("2025-04-03T14:00:00-04:00"))
                .setEnd(new DateTime("2025-04-03T14:30:00-04:00")));

        // Friday, April 4, 2025: One busy period.

        user1.add(new TimePeriod()
                .setStart(new DateTime("2025-04-04T09:00:00-04:00"))
                .setEnd(new DateTime("2025-04-04T10:00:00-04:00")));

        // Saturday, April 5, 2025: Three busy periods.
        user1.add(new TimePeriod()
                .setStart(new DateTime("2025-04-05T10:00:00-04:00"))
                .setEnd(new DateTime("2025-04-05T11:00:00-04:00")));

        user1.add(new TimePeriod()
                .setStart(new DateTime("2025-04-05T13:30:00-04:00"))
                .setEnd(new DateTime("2025-04-05T14:30:00-04:00")));

        user1.add(new TimePeriod()
                .setStart(new DateTime("2025-04-05T15:00:00-04:00"))
                .setEnd(new DateTime("2025-04-05T16:00:00-04:00")));
        busyTimes.put("user1", user1);

        // User 2
        List<TimePeriod> user2 = new ArrayList<>();

        // Sunday, March 30, 2025: One busy period.
        user2.add(new TimePeriod()
                .setStart(new DateTime("2025-03-30T08:30:00-04:00"))
                .setEnd(new DateTime("2025-03-30T09:30:00-04:00")));

        // Monday, March 31, 2025: Two busy periods.
        user2.add(new TimePeriod()
                .setStart(new DateTime("2025-03-31T11:00:00-04:00"))
                .setEnd(new DateTime("2025-03-31T12:00:00-04:00")));

        user2.add(new TimePeriod()
                .setStart(new DateTime("2025-03-31T15:00:00-04:00"))
                .setEnd(new DateTime("2025-03-31T15:30:00-04:00")));

        // Tuesday, April 1, 2025: One busy period.
        user2.add(new TimePeriod()
                .setStart(new DateTime("2025-04-01T10:00:00-04:00"))
                .setEnd(new DateTime("2025-04-01T11:00:00-04:00")));

        // Wednesday, April 2, 2025: Two busy periods.
        user2.add(new TimePeriod()
                .setStart(new DateTime("2025-04-02T08:00:00-04:00"))
                .setEnd(new DateTime("2025-04-02T09:00:00-04:00")));

        user2.add(new TimePeriod()
                .setStart(new DateTime("2025-04-02T10:00:00-04:00"))
                .setEnd(new DateTime("2025-04-02T10:30:00-04:00")));

        // Thursday, April 3, 2025: Two busy periods.
        user2.add(new TimePeriod()
                .setStart(new DateTime("2025-04-03T12:00:00-04:00"))
                .setEnd(new DateTime("2025-04-03T12:45:00-04:00")));

        user2.add(new TimePeriod()
                .setStart(new DateTime("2025-04-03T16:00:00-04:00"))
                .setEnd(new DateTime("2025-04-03T17:00:00-04:00")));

        // Friday, April 4, 2025: One busy period.
        user2.add(new TimePeriod()
                .setStart(new DateTime("2025-04-04T14:00:00-04:00"))
                .setEnd(new DateTime("2025-04-04T15:00:00-04:00")));

        // Saturday, April 5, 2025: Two busy periods.
        user2.add(new TimePeriod()
                .setStart(new DateTime("2025-04-05T09:00:00-04:00"))
                .setEnd(new DateTime("2025-04-05T10:00:00-04:00")));
        user2.add(new TimePeriod()
                .setStart(new DateTime("2025-04-05T11:00:00-04:00"))
                .setEnd(new DateTime("2025-04-05T12:00:00-04:00")));

        busyTimes.put("user2", user2);
        // User 3 
        List<TimePeriod> user3 = new ArrayList<>();
        // Sunday, March 30, 2025: Two busy periods.
        user3.add(new TimePeriod()
                .setStart(new DateTime("2025-03-30T09:15:00-04:00"))
                .setEnd(new DateTime("2025-03-30T10:15:00-04:00")));

        user3.add(new TimePeriod()
                .setStart(new DateTime("2025-03-30T15:00:00-04:00"))
                .setEnd(new DateTime("2025-03-30T15:45:00-04:00")));

        // Monday, March 31, 2025: One busy period.
        user3.add(new TimePeriod()
                .setStart(new DateTime("2025-03-31T08:45:00-04:00"))
                .setEnd(new DateTime("2025-03-31T09:45:00-04:00")));

        // Tuesday, April 1, 2025: Two busy periods.
        user3.add(new TimePeriod()
                .setStart(new DateTime("2025-04-01T13:00:00-04:00"))
                .setEnd(new DateTime("2025-04-01T14:00:00-04:00")));

        user3.add(new TimePeriod()
                .setStart(new DateTime("2025-04-01T16:00:00-04:00"))
                .setEnd(new DateTime("2025-04-01T17:00:00-04:00")));

        // Wednesday, April 2, 2025: Three busy periods.
        user3.add(new TimePeriod()
                .setStart(new DateTime("2025-04-02T09:00:00-04:00"))
                .setEnd(new DateTime("2025-04-02T09:30:00-04:00")));

        user3.add(new TimePeriod()
                .setStart(new DateTime("2025-04-02T11:00:00-04:00"))
                .setEnd(new DateTime("2025-04-02T11:30:00-04:00")));

        user3.add(new TimePeriod()
                .setStart(new DateTime("2025-04-02T14:00:00-04:00"))
                .setEnd(new DateTime("2025-04-02T15:00:00-04:00")));

        // Thursday, April 3, 2025: One busy period.
        user3.add(new TimePeriod()
                .setStart(new DateTime("2025-04-03T10:00:00-04:00"))
                .setEnd(new DateTime("2025-04-03T11:00:00-04:00")));

        // Friday, April 4, 2025: Two busy periods.
        user3.add(new TimePeriod()
                .setStart(new DateTime("2025-04-04T08:30:00-04:00"))
                .setEnd(new DateTime("2025-04-04T09:30:00-04:00")));

        user3.add(new TimePeriod()
                .setStart(new DateTime("2025-04-04T13:30:00-04:00"))
                .setEnd(new DateTime("2025-04-04T14:30:00-04:00")));

        // Saturday, April 5, 2025: One busy period.
        user3.add(new TimePeriod()
                .setStart(new DateTime("2025-04-05T10:30:00-04:00"))
                .setEnd(new DateTime("2025-04-05T11:30:00-04:00")));

        busyTimes.put("user3", user3);

        // User 4 
        List<TimePeriod> user4 = new ArrayList<>();

        // Sunday, March 30, 2025: One busy period.
        user4.add(new TimePeriod()
                .setStart(new DateTime("2025-03-30T11:00:00-04:00"))
				.setEnd(new DateTime("2025-03-30T12:00:00-04:00")));

        // Monday, March 31, 2025: Two busy periods.
        user4.add(new TimePeriod()
                .setStart(new DateTime("2025-03-31T09:00:00-04:00"))
				.setEnd(new DateTime("2025-03-31T09:45:00-04:00")));

        user4.add(new TimePeriod()
			.setStart(new DateTime("2025-03-31T13:00:00-04:00"))
				.setEnd(new DateTime("2025-03-31T13:30:00-04:00")));

        // Tuesday, April 1, 2025: One busy period.
        user4.add(new TimePeriod()
				.setStart(new DateTime("2025-04-01T10:00:00-04:00"))
				.setEnd(new DateTime("2025-04-01T11:00:00-04:00")));

        // Wednesday, April 2, 2025: Two busy periods.
        user4.add(new TimePeriod()
				.setStart(new DateTime("2025-04-02T12:00:00-04:00"))
				.setEnd(new DateTime("2025-04-02T13:00:00-04:00")));

        user4.add(new TimePeriod()
				.setStart(new DateTime("2025-04-02T15:00:00-04:00"))
				.setEnd(new DateTime("2025-04-02T16:00:00-04:00")));

        // Thursday, April 3, 2025: Two busy periods.
        user4.add(new TimePeriod()
				.setStart(new DateTime("2025-04-03T09:30:00-04:00"))
				.setEnd(new DateTime("2025-04-03T10:30:00-04:00")));

        user4.add(new TimePeriod()
				.setStart(new DateTime("2025-04-03T14:00:00-04:00"))
				.setEnd(new DateTime("2025-04-03T15:00:00-04:00")));

        // Friday, April 4, 2025: One busy period.
        user4.add(new TimePeriod()
				.setStart(new DateTime("2025-04-04T10:00:00-04:00"))
				.setEnd(new DateTime("2025-04-04T11:00:00-04:00")));

        // Saturday, April 5, 2025: Three busy periods.
        user4.add(new TimePeriod()
				.setStart(new DateTime("2025-04-05T08:00:00-04:00"))
				.setEnd(new DateTime("2025-04-05T08:30:00-04:00")));

        user4.add(new TimePeriod()
				.setStart(new DateTime("2025-04-05T12:00:00-04:00"))
				.setEnd(new DateTime("2025-04-05T12:45:00-04:00")));

        user4.add(new TimePeriod()
				.setStart(new DateTime("2025-04-05T16:00:00-04:00"))
				.setEnd(new DateTime("2025-04-05T17:00:00-04:00")));

        busyTimes.put("user4", user4);

        // User 5 
        List<TimePeriod> user5 = new ArrayList<>();

        // Sunday, March 30, 2025: Two busy periods.
        user5.add(new TimePeriod()
				.setStart(new DateTime("2025-03-30T08:00:00-04:00"))
				.setEnd(new DateTime("2025-03-30T09:00:00-04:00")));

        user5.add(new TimePeriod()
				.setStart(new DateTime("2025-03-30T17:00:00-04:00"))
				.setEnd(new DateTime("2025-03-30T18:00:00-04:00")));

        // Monday, March 31, 2025: One busy period.
        user5.add(new TimePeriod()
				.setStart(new DateTime("2025-03-31T10:30:00-04:00"))
				.setEnd(new DateTime("2025-03-31T11:30:00-04:00")));

        // Tuesday, April 1, 2025: Two busy periods.
        user5.add(new TimePeriod()
				.setStart(new DateTime("2025-04-01T09:00:00-04:00"))
				.setEnd(new DateTime("2025-04-01T10:00:00-04:00")));

        user5.add(new TimePeriod()
				.setStart(new DateTime("2025-04-01T12:00:00-04:00"))
				.setEnd(new DateTime("2025-04-01T12:30:00-04:00")));

        // Wednesday, April 2, 2025: One busy period.
        user5.add(new TimePeriod()
				.setStart(new DateTime("2025-04-02T14:00:00-04:00"))
				.setEnd(new DateTime("2025-04-02T15:00:00-04:00")));

        // Thursday, April 3, 2025: Three busy periods.
        user5.add(new TimePeriod()
				.setStart(new DateTime("2025-04-03T08:30:00-04:00"))
				.setEnd(new DateTime("2025-04-03T09:30:00-04:00")));

        user5.add(new TimePeriod()
				.setStart(new DateTime("2025-04-03T10:00:00-04:00"))
				.setEnd(new DateTime("2025-04-03T11:00:00-04:00")));

        user5.add(new TimePeriod()
				.setStart(new DateTime("2025-04-03T15:30:00-04:00"))
				.setEnd(new DateTime("2025-04-03T16:30:00-04:00")));

        // Friday, April 4, 2025: Two busy periods.
        user5.add(new TimePeriod()
				.setStart(new DateTime("2025-04-04T11:00:00-04:00"))
				.setEnd(new DateTime("2025-04-04T12:00:00-04:00")));

        user5.add(new TimePeriod()
				.setStart(new DateTime("2025-04-04T15:00:00-04:00"))
				.setEnd(new DateTime("2025-04-04T16:00:00-04:00")));

        // Saturday, April 5, 2025: One busy period.
        user5.add(new TimePeriod()
				.setStart(new DateTime("2025-04-05T09:00:00-04:00"))
				.setEnd(new DateTime("2025-04-05T10:00:00-04:00")));

        busyTimes.put("user5", user5);

        // User 6 
        List<TimePeriod> user6 = new ArrayList<>();

        // Sunday, March 30, 2025: One busy period.
        user6.add(new TimePeriod()
				.setStart(new DateTime("2025-03-30T09:30:00-04:00"))
				.setEnd(new DateTime("2025-03-30T10:30:00-04:00")));

        // Monday, March 31, 2025: Two busy periods.
        user6.add(new TimePeriod()
				.setStart(new DateTime("2025-03-31T12:00:00-04:00"))
				.setEnd(new DateTime("2025-03-31T13:00:00-04:00")));

        user6.add(new TimePeriod()
				.setStart(new DateTime("2025-03-31T16:00:00-04:00"))
				.setEnd(new DateTime("2025-03-31T17:00:00-04:00")));

        // Tuesday, April 1, 2025: One busy period.
        user6.add(new TimePeriod()
				.setStart(new DateTime("2025-04-01T08:00:00-04:00"))
				.setEnd(new DateTime("2025-04-01T09:00:00-04:00")));

        // Wednesday, April 2, 2025: Two busy periods.
        user6.add(new TimePeriod()
				.setStart(new DateTime("2025-04-02T10:00:00-04:00"))
				.setEnd(new DateTime("2025-04-02T11:00:00-04:00")));

        user6.add(new TimePeriod()
				.setStart(new DateTime("2025-04-02T13:00:00-04:00"))
				.setEnd(new DateTime("2025-04-02T14:00:00-04:00")));

        // Thursday, April 3, 2025: One busy period.
        user6.add(new TimePeriod()
				.setStart(new DateTime("2025-04-03T11:00:00-04:00"))
				.setEnd(new DateTime("2025-04-03T11:30:00-04:00")));

        // Friday, April 4, 2025: Three busy periods.
        user6.add(new TimePeriod()
				.setStart(new DateTime("2025-04-04T09:00:00-04:00"))
				.setEnd(new DateTime("2025-04-04T10:00:00-04:00")));

        user6.add(new TimePeriod()
				.setStart(new DateTime("2025-04-04T14:00:00-04:00"))
				.setEnd(new DateTime("2025-04-04T15:00:00-04:00")));

        user6.add(new TimePeriod()
				.setStart(new DateTime("2025-04-04T16:00:00-04:00"))
				.setEnd(new DateTime("2025-04-04T17:00:00-04:00")));

        // Saturday, April 5, 2025: Two busy periods.
        user6.add(new TimePeriod()
				.setStart(new DateTime("2025-04-05T10:00:00-04:00"))
				.setEnd(new DateTime("2025-04-05T10:30:00-04:00")));

        user6.add(new TimePeriod()
				.setStart(new DateTime("2025-04-05T12:00:00-04:00"))
				.setEnd(new DateTime("2025-04-05T12:30:00-04:00")));

        busyTimes.put("user6", user6);
        // User 7 
        List<TimePeriod> user7 = new ArrayList<>();

        // Sunday, March 30, 2025: Two busy periods.
        user7.add(new TimePeriod()
				.setStart(new DateTime("2025-03-30T10:00:00-04:00"))
				.setEnd(new DateTime("2025-03-30T11:00:00-04:00")));

        user7.add(new TimePeriod()
				.setStart(new DateTime("2025-03-30T15:00:00-04:00"))
				.setEnd(new DateTime("2025-03-30T15:30:00-04:00")));

        // Monday, March 31, 2025: One busy period.
        user7.add(new TimePeriod()
				.setStart(new DateTime("2025-03-31T11:00:00-04:00"))
				.setEnd(new DateTime("2025-03-31T12:00:00-04:00")));

        // Tuesday, April 1, 2025: Two busy periods.
        user7.add(new TimePeriod()
				.setStart(new DateTime("2025-04-01T07:30:00-04:00"))
				.setEnd(new DateTime("2025-04-01T08:30:00-04:00")));

        user7.add(new TimePeriod()
				.setStart(new DateTime("2025-04-01T12:30:00-04:00"))
				.setEnd(new DateTime("2025-04-01T13:30:00-04:00")));

        // Wednesday, April 2, 2025: Three busy periods.
        user7.add(new TimePeriod()
				.setStart(new DateTime("2025-04-02T09:00:00-04:00"))
				.setEnd(new DateTime("2025-04-02T10:00:00-04:00")));

        user7.add(new TimePeriod()
				.setStart(new DateTime("2025-04-02T14:00:00-04:00"))
				.setEnd(new DateTime("2025-04-02T14:30:00-04:00")));

        user7.add(new TimePeriod()
				.setStart(new DateTime("2025-04-02T16:30:00-04:00"))
				.setEnd(new DateTime("2025-04-02T17:30:00-04:00")));

        // Thursday, April 3, 2025: One busy period.
        user7.add(new TimePeriod()
				.setStart(new DateTime("2025-04-03T13:00:00-04:00"))
				.setEnd(new DateTime("2025-04-03T14:00:00-04:00")));

        // Friday, April 4, 2025: Two busy periods.
        user7.add(new TimePeriod()
				.setStart(new DateTime("2025-04-04T08:30:00-04:00"))
				.setEnd(new DateTime("2025-04-04T09:30:00-04:00")));

        user7.add(new TimePeriod()
				.setStart(new DateTime("2025-04-04T10:00:00-04:00"))
				.setEnd(new DateTime("2025-04-04T11:00:00-04:00")));

        // Saturday, April 5, 2025: One busy period.
        user7.add(new TimePeriod()
				.setStart(new DateTime("2025-04-05T15:00:00-04:00"))
				.setEnd(new DateTime("2025-04-05T16:00:00-04:00")));

        busyTimes.put("user7", user7);

        // User 8 
        List<TimePeriod> user8 = new ArrayList<>();

        // Sunday, March 30, 2025: One busy period.
        user8.add(new TimePeriod()
				.setStart(new DateTime("2025-03-30T08:30:00-04:00"))
				.setEnd(new DateTime("2025-03-30T09:30:00-04:00")));

        // Monday, March 31, 2025: Three busy periods.
        user8.add(new TimePeriod()
				.setStart(new DateTime("2025-03-31T10:00:00-04:00"))
				.setEnd(new DateTime("2025-03-31T11:00:00-04:00")));

        user8.add(new TimePeriod()
				.setStart(new DateTime("2025-03-31T14:00:00-04:00"))
				.setEnd(new DateTime("2025-03-31T14:30:00-04:00")));

        user8.add(new TimePeriod()
				.setStart(new DateTime("2025-03-31T16:00:00-04:00"))
				.setEnd(new DateTime("2025-03-31T17:00:00-04:00")));

        // Tuesday, April 1, 2025: One busy period.
        user8.add(new TimePeriod()
				.setStart(new DateTime("2025-04-01T09:30:00-04:00"))
				.setEnd(new DateTime("2025-04-01T10:30:00-04:00")));

        // Wednesday, April 2, 2025: One busy period.
        user8.add(new TimePeriod()
				.setStart(new DateTime("2025-04-02T08:00:00-04:00"))
				.setEnd(new DateTime("2025-04-02T09:00:00-04:00")));

        // Thursday, April 3, 2025: Two busy periods.
        user8.add(new TimePeriod()
				.setStart(new DateTime("2025-04-03T12:00:00-04:00"))
				.setEnd(new DateTime("2025-04-03T12:30:00-04:00")));

        user8.add(new TimePeriod()
				.setStart(new DateTime("2025-04-03T15:00:00-04:00"))
				.setEnd(new DateTime("2025-04-03T16:00:00-04:00")));

        // Friday, April 4, 2025: Two busy periods.
        user8.add(new TimePeriod()
				.setStart(new DateTime("2025-04-04T13:00:00-04:00"))
				.setEnd(new DateTime("2025-04-04T14:00:00-04:00")));

        user8.add(new TimePeriod()
				.setStart(new DateTime("2025-04-04T15:30:00-04:00"))
				.setEnd(new DateTime("2025-04-04T16:30:00-04:00")));

        // Saturday, April 5, 2025: Two busy periods.
        user8.add(new TimePeriod()
				.setStart(new DateTime("2025-04-05T08:00:00-04:00"))
				.setEnd(new DateTime("2025-04-05T09:00:00-04:00")));

        user8.add(new TimePeriod()
				.setStart(new DateTime("2025-04-05T11:00:00-04:00"))
				.setEnd(new DateTime("2025-04-05T12:00:00-04:00")));

        busyTimes.put("user8", user8);
    }
}

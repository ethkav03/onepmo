package com.example.OnePmo.model.entity;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@ActiveProfiles("test")
public class MeetingSummaryTest {

    @AfterEach
    void tearDown() {
    }

    @Test
    public void testMeetingSummary_Constructor() {
        List<String> topics = Arrays.asList("Budget", "Hiring");
        List<String> decisions = Arrays.asList("Increase headcount");
        List<MeetingSummary.ActionItem> actions = Arrays.asList(
                new MeetingSummary.ActionItem("Post job listing", "HR", "Next Week")
        );

        MeetingSummary summary = new MeetingSummary(topics, decisions, actions);

        assertThat(summary.getTopicsDiscussed()).isEqualTo(topics);
        assertThat(summary.getDecisionsMade()).isEqualTo(decisions);
        assertThat(summary.getActionItems()).isEqualTo(actions);
    }

    @Test
    public void testMeetingSummary_Builder() {
        List<String> topics = Arrays.asList("Budget", "Hiring");
        List<String> decisions = Arrays.asList("Increase headcount");
        String task = "Post job listing";
        String owner = "HR";
        String date = "Next week";



        MeetingSummary.ActionItem item = MeetingSummary.ActionItem.builder()
                .task(task)
                .owner(owner)
                .dueDate(date)
                .build();

        MeetingSummary summary = MeetingSummary.builder()
                .topicsDiscussed(topics)
                .decisionsMade(decisions)
                .actionItems(List.of(item))
                .build();

        assertThat(summary.getTopicsDiscussed()).isEqualTo(topics);
        assertThat(summary.getDecisionsMade()).isEqualTo(decisions);
        assertThat(summary.getActionItems()).isEqualTo(List.of(item));
    }

    @Test
    public void testMeetingSummary_Setters() {
        MeetingSummary summary = new MeetingSummary();
        MeetingSummary.ActionItem actionItem = new MeetingSummary.ActionItem();

        List<String> topics = Arrays.asList("Budget", "Hiring");
        List<String> decisions = Arrays.asList("Increase headcount");

        actionItem.setTask("Post job listing");
        actionItem.setOwner("HR");
        actionItem.setDueDate("Next Week");


        summary.setTopicsDiscussed(topics);
        summary.setDecisionsMade(decisions);
        summary.setActionItems(List.of(actionItem));

        assertThat(summary.getTopicsDiscussed()).isEqualTo(topics);
        assertThat(summary.getDecisionsMade()).isEqualTo(decisions);
        assertThat(summary.getActionItems()).isEqualTo(List.of(actionItem));
    }
}


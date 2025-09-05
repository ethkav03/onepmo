package com.example.OnePmo.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MeetingSummary {
    private List<String> topicsDiscussed;
    private List<String> decisionsMade;
    private List<ActionItem> actionItems;


    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class
    ActionItem {
        private String task;
        private String owner;
        private String dueDate;

    }
}


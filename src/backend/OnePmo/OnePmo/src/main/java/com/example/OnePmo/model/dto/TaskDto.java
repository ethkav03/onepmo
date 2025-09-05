package com.example.OnePmo.model.dto;

import com.example.OnePmo.model.entity.Status;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class TaskDto {
    private Long id;
    private String customTaskId;
    private Long projectId;
    private String taskDescription;
    private Long createdById;
    private LocalDateTime created;
    private LocalDate due;
    private Status status;
    private String taskHeader;
    private List<String> assignedTo;
    private List<Long> commentIds;
}


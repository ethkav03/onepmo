package com.example.OnePmo.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProjectDto {
    private Long id;
    private String projectCode;
    private String projectName;
    private Long projectLead;
    private Long projectApprover;
    private String description;
    private LocalDate created;
    private Long createdById;
    private LocalDate due;
    private List<Long> meetingTranscripts;
    private List<Long> members;
    private List<Long> tasks;
    private Long companyId;
    private Boolean isApproved;
}

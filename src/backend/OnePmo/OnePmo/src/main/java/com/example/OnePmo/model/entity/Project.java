package com.example.OnePmo.model.entity;

import com.example.OnePmo.security.EncryptionConverter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

//TODO: Possibly remove department from project

@Entity
@Table(name = "project",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"projectCode", "company_id"})
        }
)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Project {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String projectCode;
    @Convert(converter = EncryptionConverter.class)
    private String projectName;
    private Long projectLead;
    private Long projectApprover;
    @Convert(converter = EncryptionConverter.class)
    private String description;
    private LocalDate created;
    private Long createdById;
    private LocalDate due;
    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    @Builder.Default
    @ToString.Exclude
    @JsonIgnore
    private List<MeetingTranscript> meetingTranscripts = new ArrayList<>();
    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    @Builder.Default
    @ToString.Exclude
    @JsonIgnore
    private List<Task> tasks = new ArrayList<>();
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "project_member_ids", joinColumns = @JoinColumn(name = "project_id"))
    @Column(name = "user_id")
    @Builder.Default
    private List<Long> members = new ArrayList<>();
    @ManyToOne(fetch = FetchType.LAZY)
    @ToString.Exclude
    @JsonIgnore
    private Company company;
    @Builder.Default
    private Long taskCounter = 0L;
    @Builder.Default
    private Boolean isApproved = false;

    public Project(String projectName, String projectCode, Long projectLead, Company company, Long projectApprover, LocalDate created, Long createdById) {
        this.projectName = projectName;
        this.projectCode = projectCode;
        this.projectLead = projectLead;
        this.company = company;
        this.projectApprover = projectApprover;
        this.created = created;
        this.createdById = createdById;
        this.taskCounter = 0L;
        this.isApproved = false;
        this.meetingTranscripts = new ArrayList<>();
        this.tasks = new ArrayList<>();
        this.members = new ArrayList<>();
    }

    public Long incrementCounter() {
        return this.taskCounter = taskCounter + 1;
    }

}


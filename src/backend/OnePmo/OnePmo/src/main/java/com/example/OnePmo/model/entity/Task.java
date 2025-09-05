package com.example.OnePmo.model.entity;

import com.example.OnePmo.security.EncryptionConverter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


// TODO: Add relation to comments
// TODO: Add customTaskId generation
@Entity
@Table(name = "task")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Task {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String customTaskId;
    @Convert(converter = EncryptionConverter.class)
    private String taskDescription;
    private Long createdById;
    private LocalDateTime created;
    private LocalDate due;
    private Status status;
    @Convert(converter = EncryptionConverter.class)
    private String taskHeader;
    @ManyToOne
    @JoinColumn(name = "project_id", nullable = false)
    @ToString.Exclude
    @JsonIgnore
    private Project project;

    @OneToMany(mappedBy = "task", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @ToString.Exclude
    @JsonIgnore
    private List<Comment> comments = new ArrayList<>();
    @Builder.Default
    private List<String> assignedTo = new ArrayList<>();


    public Task(String customTaskId, String taskDescription, Long createdById) {
        this.customTaskId = customTaskId;
        this.taskDescription = taskDescription;
        this.createdById = createdById;
        this.comments = new ArrayList<>();
        this.assignedTo = new ArrayList<>();
        this.created = LocalDateTime.now();
    }
}


package com.example.OnePmo.model.entity;

import com.example.OnePmo.security.EncryptionConverter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "meetingTranscript")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MeetingTranscript {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private LocalDateTime date;
    @Convert(converter = EncryptionConverter.class)
    private String title;
    @Convert(converter = EncryptionConverter.class)
    @Column(columnDefinition = "TEXT")
    private String content;

    @ManyToOne
    @JoinColumn(name = "project_id", nullable = false)
    @ToString.Exclude
    @JsonIgnore
    private Project project;

    public MeetingTranscript(String title, String content) {
        this.date = LocalDateTime.now();
        this.title = title;
        this.content = content;

    }
}


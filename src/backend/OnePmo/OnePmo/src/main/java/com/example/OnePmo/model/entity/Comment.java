package com.example.OnePmo.model.entity;

import com.example.OnePmo.security.EncryptionConverter;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "comment")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Comment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long userId;
    private LocalDateTime created;
    @Convert(converter = EncryptionConverter.class)
    private String content;
    @ManyToOne
    @JoinColumn(name = "task_id", nullable = false)
    @ToString.Exclude
    @JsonIgnore
    private Task task;

    public Comment(Long userId, String content, Task task, LocalDateTime created) {
        this.userId = userId;
        this.content = content;
        this.task = task;
        this.created = created;
    }
}


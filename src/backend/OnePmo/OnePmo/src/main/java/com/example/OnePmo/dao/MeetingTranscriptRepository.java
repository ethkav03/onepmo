package com.example.OnePmo.dao;

import com.example.OnePmo.model.entity.MeetingTranscript;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MeetingTranscriptRepository extends JpaRepository<MeetingTranscript, Long> {
    Optional<List<MeetingTranscript>> findByProjectId(Long projectId);
}

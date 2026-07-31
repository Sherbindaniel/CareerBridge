package com.careerbridge.interview;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PracticeSessionRepository extends JpaRepository<InterviewSessionEntity, UUID> {

    List<InterviewSessionEntity> findAllByStudentIdOrderByStartedAtDesc(UUID studentId);

    List<InterviewSessionEntity> findByStudentId(UUID studentId);

    Optional<InterviewSessionEntity> findFirstByStudentIdOrderByStartedAtDesc(UUID studentId);
}

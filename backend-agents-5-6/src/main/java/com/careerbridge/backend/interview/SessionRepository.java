package com.careerbridge.backend.interview;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface SessionRepository extends JpaRepository<InterviewSessionEntity, UUID> {
}

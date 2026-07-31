package com.careerbridge.analytics;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PracticeConfidenceReportRepository extends JpaRepository<PracticeConfidenceReportEntity, UUID> {

    Optional<PracticeConfidenceReportEntity> findBySessionId(UUID sessionId);
}

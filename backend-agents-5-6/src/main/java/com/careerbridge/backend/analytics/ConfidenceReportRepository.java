package com.careerbridge.backend.analytics;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface ConfidenceReportRepository extends JpaRepository<ConfidenceReportEntity, UUID> {
    Optional<ConfidenceReportEntity> findBySessionId(UUID sessionId);
}

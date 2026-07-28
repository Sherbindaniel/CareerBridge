package com.careerbridge.backend.analytics;

import com.careerbridge.backend.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final ConfidenceReportRepository reportRepository;

    public ConfidenceReportEntity saveReport(ConfidenceReportRequest request) {
        ConfidenceReportEntity report = new ConfidenceReportEntity();
        report.setSessionId(request.getSessionId());
        report.setEyeContact(request.getEyeContact());
        report.setPosture(request.getPosture());
        report.setSmileScore(request.getSmileScore());
        report.setVoiceConfidence(request.getVoiceConfidence());
        report.setEmotionSummary(request.getEmotion());
        report.setCreatedAt(LocalDateTime.now());
        return reportRepository.save(report);
    }

    public ConfidenceReportEntity getReport(UUID sessionId) {
        return reportRepository.findBySessionId(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Confidence report not found for session: " + sessionId));
    }
}

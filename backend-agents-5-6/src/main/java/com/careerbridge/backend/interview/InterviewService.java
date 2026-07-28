package com.careerbridge.backend.interview;

import com.careerbridge.backend.ai.GeminiClient;
import com.careerbridge.backend.common.exception.ResourceNotFoundException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InterviewService {

    private final SessionRepository sessionRepository;
    private final GeminiClient geminiClient;
    private final ObjectMapper objectMapper;

    public InterviewSessionEntity startSession(StartSessionRequest request) {
        InterviewSessionEntity session = new InterviewSessionEntity();
        session.setStudentId(request.getStudentId());
        session.setResumeVersionId(request.getResumeVersionId());
        session.setMode(request.getMode() != null ? request.getMode() : "Technical");
        session.setStartedAt(LocalDateTime.now());
        return sessionRepository.save(session);
    }

    public Map<String, Object> evaluateSession(UUID sessionId) {
        InterviewSessionEntity session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found: " + sessionId));

        String systemPrompt = """
                You are an expert technical interviewer evaluator.
                Based on the interview session details, compute:
                - technicalScore (0-100): overall technical knowledge demonstrated
                - overallScore (0-100): combined performance score
                - summary: 1-2 sentence performance summary
                Return ONLY valid JSON: {"technicalScore": 85, "overallScore": 82, "summary": "..."}
                """;

        String userMessage = "Evaluate interview session. Mode: " + session.getMode()
                + ". Session ID: " + sessionId;

        String aiResponse = geminiClient.generate(systemPrompt, userMessage);

        try {
            Map<String, Object> result = objectMapper.readValue(aiResponse, Map.class);
            int technical = ((Number) result.getOrDefault("technicalScore", 75)).intValue();
            int overall = ((Number) result.getOrDefault("overallScore", 75)).intValue();

            session.setTechnicalScore(technical);
            session.setOverallScore(overall);
            session.setEndedAt(LocalDateTime.now());
            sessionRepository.save(session);

            return Map.of(
                    "sessionId", sessionId,
                    "technicalScore", technical,
                    "overallScore", overall,
                    "summary", result.getOrDefault("summary", "Session evaluated.")
            );
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse Gemini evaluation response");
        }
    }

    public InterviewSessionEntity getSession(UUID sessionId) {
        return sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found: " + sessionId));
    }
}

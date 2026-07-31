package com.careerbridge.backend.interview;

import com.careerbridge.ai.gemini.GeminiClient;
import com.careerbridge.backend.common.exception.ResourceNotFoundException;
import com.careerbridge.backend.entity.InterviewSession;
import com.careerbridge.backend.repository.SessionRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class InterviewService {

    private final SessionRepository sessionRepository;
    private final GeminiClient geminiClient;
    private final ObjectMapper objectMapper;

    public InterviewSession startSession(StartSessionRequest request) {
        InterviewSession session = new InterviewSession();
        session.setStudentId(request.getStudentId() != null ? request.getStudentId().toString() : null);
        session.setResumeVersionId(request.getResumeVersionId() != null ? request.getResumeVersionId().toString() : null);
        session.setMode(request.getMode() != null ? request.getMode() : "Technical");
        session.setStartedAt(LocalDateTime.now());
        return sessionRepository.save(session);
    }

    public Map<String, Object> evaluateSession(Long sessionId) {
        InterviewSession session = sessionRepository.findById(sessionId)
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

    public InterviewSession getSession(Long sessionId) {
        return sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found: " + sessionId));
    }
}

package com.careerbridge.backend.service;

import com.careerbridge.ai.gemini.GeminiClient;
import com.careerbridge.backend.dto.InterviewRequest;
import com.careerbridge.backend.dto.InterviewResponse;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;

@Service
public class InterviewerService {

    private final GeminiClient geminiClient;
    private final ObjectMapper objectMapper;

    public InterviewerService(GeminiClient geminiClient) {
        this.geminiClient = geminiClient;
        this.objectMapper = new ObjectMapper();
    }

    public InterviewResponse processResponse(InterviewRequest request) {
        String systemPrompt = """
                You are a strict but fair technical HR interviewer for a software engineering role.
                You have access to the candidate's resume context. Your job is to:
                1. Briefly evaluate the candidate's last response (1 sentence).
                2. Ask the next relevant technical or behavioral interview question based on their resume.
                Format your reply as JSON: {"feedback": "...", "next_question": "..."}
                Resume context: %s
                """.formatted(request.getResume_context());

        String aiReply = geminiClient.generate(systemPrompt, request.getUser_response());

        try {
            JsonNode root = objectMapper.readTree(aiReply);
            String feedback = root.has("feedback") ? root.get("feedback").asText() : "";
            String nextQuestion = root.has("next_question") ? root.get("next_question").asText() : aiReply;
            return new InterviewResponse(nextQuestion, feedback);
        } catch (Exception e) {
            // fallback if not valid JSON
            return new InterviewResponse(aiReply, "Feedback couldn't be parsed");
        }
    }
}

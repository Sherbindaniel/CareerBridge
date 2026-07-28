package com.careerbridge.backend.service;

import com.careerbridge.backend.dto.InterviewRequest;
import com.careerbridge.backend.dto.InterviewResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class InterviewerService {

    private final ChatClient chatClient;

    public InterviewerService(ChatClient.Builder builder) {
        this.chatClient = builder.build();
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

        String aiReply = chatClient.prompt()
                .system(systemPrompt)
                .user(request.getUser_response())
                .call()
                .content();

        // Parse simple JSON from AI response
        String feedback = extractJson(aiReply, "feedback");
        String nextQuestion = extractJson(aiReply, "next_question");

        return new InterviewResponse(nextQuestion, feedback);
    }

    private String extractJson(String json, String key) {
        try {
            String search = "\"" + key + "\"";
            int start = json.indexOf(search) + search.length();
            start = json.indexOf("\"", start) + 1;
            int end = json.indexOf("\"", start);
            return json.substring(start, end);
        } catch (Exception e) {
            return json; // fallback: return raw if parsing fails
        }
    }
}

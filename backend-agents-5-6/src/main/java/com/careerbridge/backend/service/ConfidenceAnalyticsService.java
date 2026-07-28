package com.careerbridge.backend.service;

import com.careerbridge.backend.dto.ConfidenceRequest;
import com.careerbridge.backend.dto.ConfidenceResponse;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class ConfidenceAnalyticsService {

    public ConfidenceResponse analyze(ConfidenceRequest request) {
        Map<String, Double> expressions = request.getExpressions();

        // Find dominant emotion
        String dominant = expressions.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("neutral");

        // Score: penalize nervous/sad, reward neutral/happy, factor in eye contact
        double base = expressions.getOrDefault("neutral", 0.0) * 40
                    + expressions.getOrDefault("happy", 0.0) * 30
                    - expressions.getOrDefault("sad", 0.0) * 20
                    - expressions.getOrDefault("fearful", 0.0) * 25
                    - expressions.getOrDefault("disgusted", 0.0) * 10;

        double eyeBonus = (request.getEyeContactScore() != null ? request.getEyeContactScore() : 0.5) * 20;
        double voicePenalty = (request.getVoiceTrembleScore() != null ? request.getVoiceTrembleScore() : 0.0) * 10;

        double score = Math.min(100, Math.max(0, base + eyeBonus - voicePenalty + 40));

        String feedback = buildFeedback(dominant, request.getEyeContactScore(), request.getVoiceTrembleScore());

        return new ConfidenceResponse(Math.round(score * 10.0) / 10.0, dominant, feedback);
    }

    private String buildFeedback(String emotion, Double eyeContact, Double voiceTremble) {
        StringBuilder sb = new StringBuilder();
        if ("fearful".equals(emotion) || "sad".equals(emotion)) {
            sb.append("You appear nervous — take a deep breath before answering. ");
        } else if ("happy".equals(emotion) || "neutral".equals(emotion)) {
            sb.append("Good composure! Keep it up. ");
        }
        if (eyeContact != null && eyeContact < 0.4) {
            sb.append("Try to maintain more eye contact with the camera. ");
        }
        if (voiceTremble != null && voiceTremble > 0.5) {
            sb.append("Your voice seems shaky — speak slowly and confidently.");
        }
        return sb.toString().trim();
    }
}

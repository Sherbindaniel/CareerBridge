package com.careerbridge.backend.dto;

import lombok.Data;
import java.util.Map;

@Data
public class ConfidenceRequest {
    private String sessionId;
    private Map<String, Double> expressions; // e.g. {"neutral":0.7, "happy":0.1, "sad":0.2}
    private Double eyeContactScore;          // 0.0 - 1.0
    private Double voiceTrembleScore;        // 0.0 - 1.0
}

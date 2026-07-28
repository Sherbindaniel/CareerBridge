package com.careerbridge.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ConfidenceResponse {
    private Double confidenceScore;   // 0 - 100
    private String dominantEmotion;
    private String behavioralFeedback;
}

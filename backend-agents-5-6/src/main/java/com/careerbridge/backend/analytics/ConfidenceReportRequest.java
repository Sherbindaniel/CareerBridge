package com.careerbridge.backend.analytics;

import lombok.Data;
import java.util.UUID;

@Data
public class ConfidenceReportRequest {
    private UUID sessionId;
    private Integer confidence;
    private Integer eyeContact;
    private Integer voiceConfidence;
    private Integer posture;
    private Integer smileScore;
    private String emotion;
}

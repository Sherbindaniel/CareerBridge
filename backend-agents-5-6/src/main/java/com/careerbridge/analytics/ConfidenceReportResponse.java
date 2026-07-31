package com.careerbridge.analytics;

import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class ConfidenceReportResponse {

    private UUID sessionId;
    private Integer eyeContact;
    private Integer posture;
    private Integer smileScore;
    private Integer voiceConfidence;
    private String emotionSummary;

    public static ConfidenceReportResponse from(PracticeConfidenceReportEntity entity) {
        return ConfidenceReportResponse.builder()
                .sessionId(entity.getSessionId())
                .eyeContact(entity.getEyeContact())
                .posture(entity.getPosture())
                .smileScore(entity.getSmileScore())
                .voiceConfidence(entity.getVoiceConfidence())
                .emotionSummary(entity.getEmotionSummary())
                .build();
    }
}

package com.careerbridge.analytics;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class ConfidenceReportRequest {

    @NotNull(message = "sessionId is required")
    private UUID sessionId;

    @Min(0) @Max(100)
    private Integer confidence;

    @Min(0) @Max(100)
    private Integer eyeContact;

    @Min(0) @Max(100)
    private Integer voiceConfidence;

    @Min(0) @Max(100)
    private Integer posture;

    @Min(0) @Max(100)
    private Integer smileScore;

    private String emotion;
}

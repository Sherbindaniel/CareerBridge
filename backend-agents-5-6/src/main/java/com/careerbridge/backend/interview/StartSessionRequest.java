package com.careerbridge.backend.interview;

import lombok.Data;

@Data
public class StartSessionRequest {
    private Long studentId;
    private Long resumeVersionId;
    private String mode;
}

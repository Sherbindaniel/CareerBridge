package com.careerbridge.interview;

import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class StartSessionResponse {
    private UUID sessionId;
    private UUID studentId;
    private UUID resumeVersionId;
    private String mode;
    private List<QuestionResponse> questions;
}

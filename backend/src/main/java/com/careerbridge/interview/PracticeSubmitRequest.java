package com.careerbridge.interview;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PracticeSubmitRequest {

    @NotNull(message = "sessionId is required")
    private UUID sessionId;

    @NotNull(message = "questionId is required")
    private UUID questionId;

    @NotBlank(message = "transcript answer is required")
    private String transcript;

    private Integer thinkingTimeMs;
    private Integer answerDurationMs;
    private Integer speechRate;
    private Integer fillerCount;
}

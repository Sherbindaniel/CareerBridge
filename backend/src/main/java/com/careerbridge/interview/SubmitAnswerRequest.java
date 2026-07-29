package com.careerbridge.interview;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class SubmitAnswerRequest {

    @NotNull(message = "sessionId is required")
    private UUID sessionId;

    @NotNull(message = "questionId is required")
    private UUID questionId;

    @NotBlank(message = "Answer cannot be empty")
    private String answer;

    private Integer thinkingTimeMs;
    private Integer answerDurationMs;
    private Integer speechRate;
    private Integer fillerCount;
}

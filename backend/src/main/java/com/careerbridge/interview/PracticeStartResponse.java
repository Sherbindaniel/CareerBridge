package com.careerbridge.interview;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PracticeStartResponse {
    private UUID sessionId;
    private UUID studentId;
    private UUID questionId;
    private String question;
    private Integer questionNumber;
    private Integer totalQuestions;
    private Boolean isCompleted;
}

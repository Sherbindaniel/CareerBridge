package com.careerbridge.interview;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PracticeSubmitResponse {
    private UUID sessionId;
    private UUID questionId;
    private String question;
    private Integer questionNumber;
    private Integer totalQuestions;
    private Boolean isCompleted;
    private String lastAnswerFeedbackTip;
    private SessionReportResponse sessionReport;
}

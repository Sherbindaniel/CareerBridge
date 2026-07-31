package com.careerbridge.interview;

import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class SubmitAnswerResponse {
    private UUID answerId;
    private UUID feedbackId;
    private Integer grammarScore;
    private Integer fluencyScore;
    private Integer technicalScore;
    private Integer vocabularyScore;
    private String correctedAnswer;
    private String betterAnswer;
    private List<String> tips;
    private String nextDifficulty;
}

package com.careerbridge.interview;

import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class FeedbackResponse {

    private UUID feedbackId;
    private UUID answerId;
    private Integer grammarScore;
    private Integer fluencyScore;
    private Integer vocabularyScore;
    private Integer technicalScore;
    private String correctedAnswer;
    private String betterAnswer;
    private List<String> tips;

    public static FeedbackResponse from(InterviewFeedbackEntity entity) {
        return FeedbackResponse.builder()
                .feedbackId(entity.getId())
                .answerId(entity.getAnswerId())
                .grammarScore(entity.getGrammarScore())
                .fluencyScore(entity.getFluencyScore())
                .vocabularyScore(entity.getVocabularyScore())
                .technicalScore(entity.getTechnicalScore())
                .correctedAnswer(entity.getCorrectedAnswer())
                .betterAnswer(entity.getBetterAnswer())
                .build();
    }
}

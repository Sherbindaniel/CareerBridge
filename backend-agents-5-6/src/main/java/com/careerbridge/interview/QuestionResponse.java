package com.careerbridge.interview;

import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class QuestionResponse {
    private UUID questionId;
    private String category;
    private String difficulty;
    private String question;
    private int orderIndex;
}

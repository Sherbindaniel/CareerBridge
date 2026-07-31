package com.careerbridge.interview;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdaptiveQuestionRequest {
    private String previousQuestion;
    private String studentAnswer;
    private String targetRole;
}

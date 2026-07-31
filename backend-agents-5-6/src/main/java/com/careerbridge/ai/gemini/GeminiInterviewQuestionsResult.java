package com.careerbridge.ai.gemini;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class GeminiInterviewQuestionsResult {

    private List<QuestionItem> questions;

    @Getter
    @Setter
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class QuestionItem {
        private String category;
        private String difficulty;
        private String question;
        private List<String> expectedKeywords;
    }
}

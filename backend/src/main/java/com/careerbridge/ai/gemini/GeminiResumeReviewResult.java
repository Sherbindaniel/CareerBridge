package com.careerbridge.ai.gemini;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class GeminiResumeReviewResult {

    private Integer atsScore;
    private List<String> strengths;
    private List<String> missingKeywords;
    private List<SuggestionItem> suggestions;

    @Getter
    @Setter
    public static class SuggestionItem {
        private String category;
        private String severity;
        private String message;
    }
}

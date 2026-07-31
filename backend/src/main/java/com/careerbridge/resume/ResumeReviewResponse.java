package com.careerbridge.resume;

import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class ResumeReviewResponse {

    private UUID resumeVersionId;
    private Integer atsScore;
    private List<String> strengths;
    private List<String> missingKeywords;
    private List<SuggestionResponse> suggestions;
}

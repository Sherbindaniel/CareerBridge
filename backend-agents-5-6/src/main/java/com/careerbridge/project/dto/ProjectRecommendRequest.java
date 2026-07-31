package com.careerbridge.project.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ProjectRecommendRequest(
        String studentId,
        Object syllabusAnalysis,
        String studentInterests,
        String preferredTechStack
) {
}

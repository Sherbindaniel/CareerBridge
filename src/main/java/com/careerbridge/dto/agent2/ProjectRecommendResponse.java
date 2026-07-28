package com.careerbridge.dto.agent2;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ProjectRecommendResponse(
        List<ProjectRecommendationDto> projects,
        String mentorSummary
) {
}

package com.careerbridge.dto.agent2;

import com.careerbridge.dto.agent1.SyllabusAnalysisResponse;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ProjectRecommendRequest(
        @NotNull(message = "syllabusAnalysis is required — use Agent 1 JSON output")
        @Valid
        SyllabusAnalysisResponse syllabusAnalysis,

        @NotBlank(message = "studentInterests is required")
        @Size(min = 3, max = 2000)
        String studentInterests,

        @NotBlank(message = "preferredTechStack is required")
        @Size(min = 2, max = 1000)
        String preferredTechStack
) {
}

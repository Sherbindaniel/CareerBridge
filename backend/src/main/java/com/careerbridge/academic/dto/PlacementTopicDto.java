package com.careerbridge.academic.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PlacementTopicDto(
        String topic,
        String relevance,
        List<String> suggestedCompaniesOrRoles
) {
}

package com.careerbridge.dto.agent2;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ProjectRecommendationDto(
        String projectName,
        String problemStatement,
        String difficulty,
        List<String> techStack,
        List<String> requiredSkills,
        String architecture,
        DatabaseDesignDto databaseDesign,
        List<RestApiEndpointDto> restApis,
        List<String> folderStructure,
        List<String> coreFeatures,
        List<String> advancedFeatures,
        List<String> learningOutcomes,
        String resumeValue,
        String placementRelevance,
        EstimatedCompletionTimeDto estimatedCompletionTime
) {
}

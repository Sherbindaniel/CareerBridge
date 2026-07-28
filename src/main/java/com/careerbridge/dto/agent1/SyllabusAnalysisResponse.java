package com.careerbridge.dto.agent1;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SyllabusAnalysisResponse(
        List<String> subjects,
        List<UnitDto> units,
        List<String> topics,
        List<ImportantConceptDto> importantConcepts,
        List<PlacementTopicDto> placementRelevantTopics,
        List<String> prerequisites,
        String difficultyLevel,
        EstimatedLearningTimeDto estimatedLearningTime,
        List<WeeklyRoadmapDto> weeklyStudyRoadmap,
        List<TopicPriorityDto> topicPriority,
        List<InterviewImportanceDto> interviewImportance,
        List<String> learningRecommendations
) {
}

package com.careerbridge.academic.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SyllabusAnalysisResponse(
        List<SubjectPriorityDto> subjectPriorities,
        List<String> subjects,
        List<UnitDto> units,
        List<String> topics,
        List<ImportantConceptDto> importantConcepts,
        List<PlacementTopicDto> placementRelevantTopics,
        String overallAssessment,
        List<String> prerequisites,
        String difficultyLevel,
        EstimatedLearningTimeDto estimatedLearningTime,
        List<WeeklyRoadmapDto> weeklyStudyRoadmap,
        List<TopicPriorityDto> topicPriority,
        List<InterviewImportanceDto> interviewImportance,
        List<String> learningRecommendations
) {
}

package com.careerbridge.util;

import com.careerbridge.dto.agent1.SyllabusAnalysisResponse;
import com.careerbridge.dto.agent2.ProjectRecommendResponse;
import com.careerbridge.dto.agent2.ProjectRecommendationDto;
import com.careerbridge.exception.InvalidAiResponseException;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AgentResponseValidator {

    public void validate(SyllabusAnalysisResponse response) {
        if (response == null) {
            throw new InvalidAiResponseException("Syllabus analysis response is null");
        }
        requireNonEmpty(response.subjects(), "subjects");
        requireNonEmpty(response.topics(), "topics");
        if (response.difficultyLevel() == null || response.difficultyLevel().isBlank()) {
            throw new InvalidAiResponseException("difficultyLevel is required");
        }
        if (response.estimatedLearningTime() == null) {
            throw new InvalidAiResponseException("estimatedLearningTime is required");
        }
        requireNonEmpty(response.weeklyStudyRoadmap(), "weeklyStudyRoadmap");
        requireNonEmpty(response.learningRecommendations(), "learningRecommendations");
    }

    public void validate(ProjectRecommendResponse response) {
        if (response == null) {
            throw new InvalidAiResponseException("Project recommendation response is null");
        }
        List<ProjectRecommendationDto> projects = response.projects();
        if (projects == null || projects.size() != 5) {
            throw new InvalidAiResponseException(
                    "Expected exactly 5 projects, got " + (projects == null ? 0 : projects.size()));
        }
        for (int i = 0; i < projects.size(); i++) {
            ProjectRecommendationDto p = projects.get(i);
            if (p.projectName() == null || p.projectName().isBlank()) {
                throw new InvalidAiResponseException("Project " + (i + 1) + " missing projectName");
            }
            if (p.problemStatement() == null || p.problemStatement().isBlank()) {
                throw new InvalidAiResponseException("Project " + (i + 1) + " missing problemStatement");
            }
            requireNonEmpty(p.techStack(), "projects[" + i + "].techStack");
            requireNonEmpty(p.coreFeatures(), "projects[" + i + "].coreFeatures");
        }
    }

    private static void requireNonEmpty(List<?> list, String field) {
        if (list == null || list.isEmpty()) {
            throw new InvalidAiResponseException(field + " must not be empty");
        }
    }
}

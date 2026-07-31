package com.careerbridge.common.util;

import com.careerbridge.common.exception.InvalidAiResponseException;
import com.careerbridge.academic.dto.SyllabusAnalysisResponse;
import com.careerbridge.project.dto.ProjectRecommendResponse;
import org.springframework.stereotype.Component;

@Component
public class AgentResponseValidator {

    public void validate(SyllabusAnalysisResponse response) {
        if (response == null) {
            throw new InvalidAiResponseException("Syllabus response must not be null");
        }
        if (response.topics() == null || response.topics().isEmpty()) {
            if (response.placementRelevantTopics() == null || response.placementRelevantTopics().isEmpty()) {
                throw new InvalidAiResponseException("Syllabus response contains no topics or placement topics");
            }
        }
    }

    public void validate(ProjectRecommendResponse response) {
        if (response == null) {
            throw new InvalidAiResponseException("Project recommendation response must not be null");
        }
        if (response.projects() == null || response.projects().isEmpty()) {
            throw new InvalidAiResponseException("Project response must contain at least one project recommendation");
        }
    }
}

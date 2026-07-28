package com.careerbridge.service.impl;

import com.careerbridge.dto.agent2.ProjectRecommendRequest;
import com.careerbridge.dto.agent2.ProjectRecommendResponse;
import com.careerbridge.exception.InvalidAiResponseException;
import com.careerbridge.prompts.ProjectMentorPrompts;
import com.careerbridge.service.GeminiService;
import com.careerbridge.service.ProjectMentorService;
import com.careerbridge.util.AgentResponseValidator;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

@Service
public class ProjectMentorServiceImpl implements ProjectMentorService {

    private final GeminiService geminiService;
    private final ObjectMapper objectMapper;
    private final AgentResponseValidator responseValidator;

    public ProjectMentorServiceImpl(
            GeminiService geminiService,
            ObjectMapper objectMapper,
            AgentResponseValidator responseValidator
    ) {
        this.geminiService = geminiService;
        this.objectMapper = objectMapper;
        this.responseValidator = responseValidator;
    }

    @Override
    public ProjectRecommendResponse recommendProjects(ProjectRecommendRequest request) {
        String userPrompt;
        try {
            userPrompt = ProjectMentorPrompts.userPrompt(
                    request.syllabusAnalysis(),
                    request.studentInterests(),
                    request.preferredTechStack(),
                    objectMapper
            );
        } catch (JsonProcessingException e) {
            throw new InvalidAiResponseException("Could not serialize syllabus analysis for prompt", e);
        }

        ProjectRecommendResponse response = geminiService.generateJson(
                ProjectMentorPrompts.SYSTEM_INSTRUCTION,
                userPrompt,
                ProjectRecommendResponse.class
        );
        responseValidator.validate(response);
        return response;
    }
}

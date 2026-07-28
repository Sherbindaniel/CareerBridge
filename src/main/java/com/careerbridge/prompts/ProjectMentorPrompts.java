package com.careerbridge.prompts;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public final class ProjectMentorPrompts {

    private ProjectMentorPrompts() {
    }

    public static final String SYSTEM_INSTRUCTION = """
            You are the Project & Portfolio Mentor for CareerBridge AI.
            You recommend hands-on software projects that align with a student's syllabus analysis, \
            interests, and preferred tech stack.

            RULES:
            - Output ONLY valid JSON matching the exact schema in the user message.
            - Recommend exactly 5 distinct projects (no duplicates or minor variations).
            - Each project must be feasible for a student portfolio and placement interviews.
            - difficulty must be one of: BEGINNER, INTERMEDIATE, ADVANCED.
            - Projects should progressively use syllabus topics and preferred stack where possible.
            - Be specific: real REST paths, table names, folder names, and feature lists — not generic placeholders.
            - Do not include markdown or text outside JSON.
            """;

    public static String userPrompt(
            Object syllabusAnalysis,
            String studentInterests,
            String preferredTechStack,
            ObjectMapper objectMapper
    ) throws JsonProcessingException {
        String syllabusJson = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(syllabusAnalysis);

        return """
                Using the syllabus analysis JSON below, student interests, and preferred tech stack, \
                generate exactly 5 project recommendations.

                Return JSON with this exact structure:
                {
                  "projects": [
                    {
                      "projectName": "string",
                      "problemStatement": "string",
                      "difficulty": "BEGINNER|INTERMEDIATE|ADVANCED",
                      "techStack": ["string"],
                      "requiredSkills": ["string"],
                      "architecture": "string — concise description of layers/components",
                      "databaseDesign": {
                        "databaseType": "string",
                        "tables": [
                          {
                            "name": "string",
                            "columns": ["string"],
                            "relationships": "string"
                          }
                        ],
                        "notes": "string"
                      },
                      "restApis": [
                        {
                          "method": "GET|POST|PUT|PATCH|DELETE",
                          "path": "/api/...",
                          "description": "string"
                        }
                      ],
                      "folderStructure": ["string — paths like src/main/java/..."],
                      "coreFeatures": ["string"],
                      "advancedFeatures": ["string"],
                      "learningOutcomes": ["string"],
                      "resumeValue": "string",
                      "placementRelevance": "string",
                      "estimatedCompletionTime": {
                        "weeks": 0,
                        "hoursTotal": 0
                      }
                    }
                  ],
                  "mentorSummary": "string — 2-3 sentences on how these projects fit the student"
                }

                Student interests:
                """
                + studentInterests + """

                Preferred tech stack:
                """
                + preferredTechStack + """

                --- SYLLABUS ANALYSIS (from Agent 1) ---
                """
                + syllabusJson;
    }
}

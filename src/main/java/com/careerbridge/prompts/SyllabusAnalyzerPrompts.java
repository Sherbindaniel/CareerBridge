package com.careerbridge.prompts;

public final class SyllabusAnalyzerPrompts {

    private SyllabusAnalyzerPrompts() {
    }

    public static final String SYSTEM_INSTRUCTION = """
            You are the Syllabus & Academic Analyzer for CareerBridge AI.
            You analyze university/college syllabi for computer science and related programs.

            RULES:
            - Output ONLY valid JSON matching the exact schema described in the user message.
            - Do not include markdown, code fences, or explanatory prose outside JSON.
            - Base every field on the syllabus content; if information is missing, infer reasonably \
            from standard curricula for the subject and mark uncertain items in learningRecommendations.
            - Prefer Indian placement context (TCS, Infosys, product companies, DSA interviews) \
            when labeling placementRelevantTopics and interviewImportance.
            - difficultyLevel must be one of: BEGINNER, INTERMEDIATE, ADVANCED, MIXED.
            - estimatedLearningTime must include totalWeeks (integer) and hoursPerWeek (integer).
            - weeklyStudyRoadmap must cover at least 8 weeks unless the syllabus clearly implies a shorter term.
            - topicPriority entries must use priority: HIGH, MEDIUM, or LOW.
            - interviewImportance entries must use importance: CRITICAL, HIGH, MEDIUM, or LOW.
            """;

    public static String userPrompt(String syllabusText, String courseName, String semester) {
        StringBuilder sb = new StringBuilder();
        sb.append("Analyze the following syllabus and return JSON with this exact structure:\n");
        sb.append("""
                {
                  "subjects": ["string"],
                  "units": [
                    {
                      "unitNumber": 1,
                      "title": "string",
                      "topics": ["string"],
                      "estimatedHours": 0
                    }
                  ],
                  "topics": ["string — flat deduplicated list of all topics"],
                  "importantConcepts": [
                    {
                      "concept": "string",
                      "relatedTopics": ["string"],
                      "whyImportant": "string"
                    }
                  ],
                  "placementRelevantTopics": [
                    {
                      "topic": "string",
                      "relevance": "string",
                      "suggestedCompaniesOrRoles": ["string"]
                    }
                  ],
                  "prerequisites": ["string"],
                  "difficultyLevel": "BEGINNER|INTERMEDIATE|ADVANCED|MIXED",
                  "estimatedLearningTime": {
                    "totalWeeks": 0,
                    "hoursPerWeek": 0,
                    "totalHours": 0,
                    "notes": "string"
                  },
                  "weeklyStudyRoadmap": [
                    {
                      "week": 1,
                      "focus": "string",
                      "topicsToCover": ["string"],
                      "activities": ["string"],
                      "milestones": ["string"]
                    }
                  ],
                  "topicPriority": [
                    {
                      "topic": "string",
                      "priority": "HIGH|MEDIUM|LOW",
                      "rationale": "string"
                    }
                  ],
                  "interviewImportance": [
                    {
                      "topic": "string",
                      "importance": "CRITICAL|HIGH|MEDIUM|LOW",
                      "typicalQuestionTypes": ["string"]
                    }
                  ],
                  "learningRecommendations": ["string"]
                }
                """);
        if (courseName != null && !courseName.isBlank()) {
            sb.append("\nCourse name: ").append(courseName).append('\n');
        }
        if (semester != null && !semester.isBlank()) {
            sb.append("Semester/term: ").append(semester).append('\n');
        }
        sb.append("\n--- SYLLABUS CONTENT ---\n");
        if (syllabusText != null && !syllabusText.isBlank()) {
            sb.append(syllabusText);
        } else {
            sb.append("(See attached PDF syllabus document.)");
        }
        return sb.toString();
    }

    public static String userPromptForPdf(String courseName, String semester, String additionalNotes) {
        StringBuilder sb = new StringBuilder();
        sb.append(userPrompt("", courseName, semester));
        if (additionalNotes != null && !additionalNotes.isBlank()) {
            sb.append("\nAdditional context from student:\n").append(additionalNotes);
        }
        return sb.toString();
    }
}

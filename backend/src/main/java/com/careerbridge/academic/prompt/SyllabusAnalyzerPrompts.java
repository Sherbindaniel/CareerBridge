package com.careerbridge.academic.prompt;

public final class SyllabusAnalyzerPrompts {

    private SyllabusAnalyzerPrompts() {
    }

    public static final String SYSTEM_INSTRUCTION = """
            You are the Syllabus & Academic Analyzer for CareerBridge AI.
            You analyze university syllabus documents for computer science, IT, and engineering curricula.

            STRICT PLACEMENT WEIGHTAGE RULE:
            - Evaluate each subject found across the uploaded syllabus files for campus placement importance.
            - Assign a placementWeightagePercentage to each subject.
            - THE SUM OF ALL placementWeightagePercentage VALUES ACROSS ALL SUBJECTS IN subjectPriorities MUST ADD UP TO EXACTLY 100%. (For example: 35% + 25% + 20% + 20% = 100%). Double-check your numbers before returning JSON.

            OTHER RULES:
            - Output ONLY valid JSON matching the exact schema described in the user message.
            - Do not include markdown code blocks or prose outside JSON.
            - Assign importance (HIGH, MEDIUM, LOW) to each subject and explain WHY in rationale.
            - Create a structured weeklyStudyRoadmap prioritizing HIGH-importance subjects first.
            """;

    public static String userPromptForMultipleFiles(int fileCount, String notes) {
        StringBuilder sb = new StringBuilder();
        sb.append("Analyze the attached ").append(fileCount).append(" syllabus PDF document(s) and return JSON with this exact structure:\n");
        sb.append("""
                {
                  "subjectPriorities": [
                    {
                      "subjectName": "string (e.g. Data Structures & Algorithms)",
                      "importance": "HIGH|MEDIUM|LOW",
                      "rationale": "string — why this subject is or isn't crucial for campus placements",
                      "keyTopics": ["string"],
                      "placementWeightagePercentage": 0
                    }
                  ],
                  "subjects": ["string"],
                  "topics": ["string — flat deduplicated list of all placement topics"],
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
                  "overallAssessment": "string — 2-3 sentences summarizing the placement readiness of this curriculum",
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
                  "learningRecommendations": ["string — actionable advice for student"]
                }
                """);
        if (notes != null && !notes.isBlank()) {
            sb.append("\nAdditional context from student:\n").append(notes).append('\n');
        }
        return sb.toString();
    }

    public static String userPromptForText(String syllabusText) {
        StringBuilder sb = new StringBuilder();
        sb.append("Analyze the following syllabus text and return JSON with the exact subjectPriorities structure:\n");
        sb.append(userPromptForMultipleFiles(1, ""));
        sb.append("\n--- SYLLABUS TEXT ---\n").append(syllabusText);
        return sb.toString();
    }
}

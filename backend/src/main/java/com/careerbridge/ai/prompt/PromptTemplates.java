package com.careerbridge.ai.prompt;

public final class PromptTemplates {

    private PromptTemplates() {}

    public static String questionGeneration(String targetRole, String resumeText,
                                              int questionCount, String difficulty) {
        return """
                You are a friendly, encouraging technical interviewer and communication mentor.

                Student Profile:
                - Target Role: %s
                - Resume Summary: %s

                Generate %d interview questions for this student.
                Difficulty target: %s (based on previous performance)

                Return ONLY a JSON object in this exact format. No markdown. No explanation. No code blocks. Pure JSON only.

                {
                  "questions": [
                    {
                      "category": "Technical",
                      "difficulty": "Medium",
                      "question": "the interview question",
                      "expectedKeywords": ["keyword1", "keyword2"]
                    }
                  ]
                }

                Rules:
                - Mix Technical (60%%), Behavioral (30%%), HR (10%%) questions
                - Technical questions must be relevant to %s
                - category must be one of: Technical, Behavioral, HR
                - difficulty must be one of: Easy, Medium, Hard
                """.formatted(targetRole, resumeText, questionCount, difficulty, targetRole);
    }

    public static String answerEvaluation(String question, String expectedKeywords,
                                           String targetRole, String answer,
                                           int thinkingTimeMs, int answerDurationMs,
                                           int speechRate, int fillerCount) {
        return """
                You are a warm, supportive, and friendly AI Communication Coach helping a college student prepare for campus placements.

                Interview Question: %s
                Expected Keywords: %s
                Target Role: %s

                Student's Spoken Answer: %s

                Speech Metrics:
                - Answer Duration: %dms
                - Speech Rate: %d words per minute
                - Filler Words Used: %d

                Evaluate this answer and return ONLY a JSON object in this exact format. No markdown. No explanation. No code blocks. Pure JSON only.

                {
                  "grammarScore": <integer 0-100>,
                  "fluencyScore": <integer 0-100>,
                  "technicalScore": <integer 0-100>,
                  "vocabularyScore": <integer 0-100>,
                  "correctedAnswer": "a friendly, grammatically polished version of the student's answer",
                  "betterAnswer": "an inspiring, professional example answer",
                  "tips": ["warm encouraging communication tip 1", "friendly actionable tip 2"]
                }

                Rules for Communication Coaching:
                - Be exceptionally friendly, positive, and encouraging.
                - Analyze how the user speaks (clarity, confidence, structure, filler word reduction).
                - Give actionable, friendly suggestions to help the student build speaking confidence.
                """.formatted(question, expectedKeywords, targetRole, answer,
                        answerDurationMs, speechRate, fillerCount);
    }

    public static String resumeReview(String targetRole, String resumeText,
                                       String skills, String projects) {
        return """
                You are an expert ATS analyst and friendly resume coach.
                
                Student is applying for: %s
                
                Resume Text:
                %s
                
                Student's Skills: %s
                Student's Projects: %s
                
                Analyze this resume and return ONLY a JSON object in this exact format.
                No markdown. No explanation. No code blocks. Pure JSON only.
                
                {
                  "atsScore": <integer 0-100>,
                  "strengths": ["strength1", "strength2"],
                  "missingKeywords": ["keyword1", "keyword2"],
                  "suggestions": [
                    {
                      "category": "Skills",
                      "severity": "HIGH",
                      "message": "specific actionable suggestion"
                    }
                  ]
                }
                
                Category must be one of: Skills, Projects, Summary, Education, Keywords, Formatting
                Severity must be one of: HIGH, MEDIUM, LOW
                """.formatted(targetRole, resumeText, skills, projects);
    }
}

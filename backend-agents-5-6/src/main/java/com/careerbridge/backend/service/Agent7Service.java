package com.careerbridge.backend.service;

import com.careerbridge.ai.gemini.GeminiClient;
import org.springframework.stereotype.Service;

@Service
public class Agent7Service {

    private final GeminiClient geminiClient;

    public Agent7Service(GeminiClient geminiClient) {
        this.geminiClient = geminiClient;
    }

    public String generateAptitudeDiagnostic(String aptitudeLevel) {
        String systemPrompt = "You are Agent 7, an expert Aptitude and Coding Coach. " +
                "You must generate exactly 10 UNIQUE, DISTINCT aptitude questions. " +
                "Do NOT repeat the same pattern, numbers, or text across questions. " +
                "Include a mix of: Number series/pattern logic, Quantitative (ratios/percentages/speed), " +
                "Logical reasoning (syllogisms/arrangements), and Verbal reasoning. " +
                "The difficulty of these questions MUST match the user's requested level: " + aptitudeLevel + ". " +
                "Output strictly a JSON array of objects matching this exact format: " +
                "[\n" +
                "  {\n" +
                "    \"id\": \"q1\",\n" +
                "    \"text\": \"<The question text>\",\n" +
                "    \"options\": [\"<Option A>\", \"<Option B>\", \"<Option C>\", \"<Option D>\"],\n" +
                "    \"correct\": <integer 0-3 representing index of correct option>,\n" +
                "    \"category\": \"<Category Name>\",\n" +
                "    \"difficulty\": \"<Difficulty Level>\"\n" +
                "  }\n" +
                "] " +
                "Do NOT wrap the JSON in markdown blocks (like ```json), just output the raw JSON array string.";

        String userPrompt = "Generate 10 unique aptitude questions at the " + aptitudeLevel + " level.";
        
        return geminiClient.generate(systemPrompt, userPrompt);
    }

    public String generateRoadmap(String aptitudePerformance, String submittedCode, String targetCompany) {
        String systemPrompt = "You are an expert Career Coach AI. Generate a structured technical roadmap for the user based on these exact inputs:\n" +
                "1. Target Company: " + targetCompany + " (Adjust the difficulty and focus areas accordingly).\n" +
                "2. Aptitude Results: " + aptitudePerformance + " (Include specific modules in the roadmap to fix their weak areas).\n" +
                "3. Code Quality: " + submittedCode + " (Analyze their code. If they use poor naming conventions or lack optimization, add 'Clean Code' or 'DSA Optimization' to their roadmap).\n" +
                "Do not generate a generic roadmap. Make it explicitly tied to these inputs.\n\n" +
                "Respond strictly with a JSON array where each object has:\n" +
                " - id (unique string)\n" +
                " - text (task description)\n" +
                " - type (either 'Aptitude' or 'Coding')\n" +
                " - difficulty (e.g. 'Medium')\n" +
                "Do NOT wrap with ```json.";

        String userPrompt = "Please generate my personalized technical roadmap.";
        return geminiClient.generate(systemPrompt, userPrompt).replace("```json", "").replace("```", "").trim();
    }
}

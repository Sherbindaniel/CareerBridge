package com.careerbridge.backend.service;

import com.careerbridge.ai.gemini.GeminiClient;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class Agent3Service {

    private final GeminiClient geminiClient;

    public Agent3Service(GeminiClient geminiClient) {
        this.geminiClient = geminiClient;
    }

    public String optimizeResume(Map<String, String> resumeData) {
        String rawResumeText = resumeData.getOrDefault("resumeText", "");
        
        String prompt = "You are an elite ATS (Applicant Tracking System) optimizer and professional resume writer.\n" +
                "I am providing you with the text content of a resume. Your task is to rewrite it to be highly ATS-friendly.\n" +
                "Rules:\n" +
                "1. Add missing critical backend keywords natively into the experience (e.g., Docker, Redis, CI/CD, Kubernetes, Microservices).\n" +
                "2. Quantify achievements (e.g., 'improved performance by 30%').\n" +
                "3. Use strong action verbs.\n" +
                "4. You MUST return ONLY a raw JSON object (do not wrap in markdown ```json...```). The JSON must have two fields:\n" +
                "   - 'suggestions': A string array of 3-4 specific actionable bullet points explaining what you changed and why.\n" +
                "   - 'optimizedResumeHtml': A beautifully formatted HTML string of the entire resume using standard fonts, <h1>/<h2> headers, <hr> lines, and <ul> lists. It should look like a professional A4 resume.\n\n" +
                "Resume Content:\n" +
                rawResumeText;

        String response = geminiClient.callGemini(prompt);
        // Clean up markdown block if Gemini still returns it
        if (response.startsWith("```json")) {
            response = response.substring(7);
        }
        if (response.startsWith("```")) {
            response = response.substring(3);
        }
        if (response.endsWith("```")) {
            response = response.substring(0, response.length() - 3);
        }
        return response.trim();
    }
}

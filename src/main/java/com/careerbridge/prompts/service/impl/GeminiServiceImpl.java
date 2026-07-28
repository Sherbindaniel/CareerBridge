package com.careerbridge.service.impl;

import com.careerbridge.client.GeminiClient;
import com.careerbridge.service.GeminiService;
import com.careerbridge.util.JsonResponseExtractor;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Service;

@Service
public class GeminiServiceImpl implements GeminiService {

    private final GeminiClient geminiClient;
    private final JsonResponseExtractor jsonResponseExtractor;

    public GeminiServiceImpl(GeminiClient geminiClient, JsonResponseExtractor jsonResponseExtractor) {
        this.geminiClient = geminiClient;
        this.jsonResponseExtractor = jsonResponseExtractor;
    }

    @Override
    public <T> T generateJson(String systemInstruction, String userPrompt, Class<T> responseType) {
        String raw = geminiClient.generateText(systemInstruction, userPrompt);
        return jsonResponseExtractor.extract(raw, responseType);
    }

    @Override
    public <T> T generateJsonFromPdf(
            String systemInstruction,
            String userPrompt,
            byte[] pdfBytes,
            String mimeType,
            Class<T> responseType
    ) {
        String raw = geminiClient.generateTextWithPdf(systemInstruction, userPrompt, pdfBytes, mimeType);
        return jsonResponseExtractor.extract(raw, responseType);
    }

    @Override
    public JsonNode generateJsonNode(String systemInstruction, String userPrompt) {
        String raw = geminiClient.generateText(systemInstruction, userPrompt);
        return jsonResponseExtractor.extractJsonNode(raw);
    }

    @Override
    public JsonNode generateJsonNodeFromPdf(
            String systemInstruction,
            String userPrompt,
            byte[] pdfBytes,
            String mimeType
    ) {
        String raw = geminiClient.generateTextWithPdf(systemInstruction, userPrompt, pdfBytes, mimeType);
        return jsonResponseExtractor.extractJsonNode(raw);
    }
}

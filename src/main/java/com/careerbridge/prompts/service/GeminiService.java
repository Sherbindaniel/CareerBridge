package com.careerbridge.service;

import com.fasterxml.jackson.databind.JsonNode;

public interface GeminiService {

    <T> T generateJson(String systemInstruction, String userPrompt, Class<T> responseType);

    <T> T generateJsonFromPdf(
            String systemInstruction,
            String userPrompt,
            byte[] pdfBytes,
            String mimeType,
            Class<T> responseType
    );

    JsonNode generateJsonNode(String systemInstruction, String userPrompt);

    JsonNode generateJsonNodeFromPdf(
            String systemInstruction,
            String userPrompt,
            byte[] pdfBytes,
            String mimeType
    );
}

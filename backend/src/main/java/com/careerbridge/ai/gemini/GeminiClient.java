package com.careerbridge.ai.gemini;

import com.careerbridge.common.exception.AiServiceException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Component
public class GeminiClient {

    private static final Logger log = LoggerFactory.getLogger(GeminiClient.class);

    private static final String GEMINI_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/{model}:generateContent?key={key}";

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.model}")
    private String model;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @jakarta.annotation.PostConstruct
    void init() {
        log.info("GeminiClient init — model: {}, key prefix: {}", model,
                apiKey != null && apiKey.length() > 6 ? apiKey.substring(0, 6) : "TOO_SHORT");
    }

    public String call(String prompt) {
        try {
            return doCall(prompt);
        } catch (AiServiceException e) {
            throw e;
        } catch (HttpClientErrorException e) {
            log.error("Gemini HTTP {} error: {}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new AiServiceException("Gemini API error: " + e.getStatusCode() + " - " + e.getResponseBodyAsString());
        } catch (HttpServerErrorException e) {
            log.error("Gemini server error {}: {}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new AiServiceException("Gemini server error: " + e.getResponseBodyAsString());
        } catch (Exception e) {
            log.error("Gemini call failed: {}", e.getMessage(), e);
            throw new AiServiceException("AI service temporarily unavailable: " + e.getMessage());
        }
    }

    private String doCall(String prompt) throws Exception {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> body = Map.of(
                "contents", List.of(
                        Map.of("parts", List.of(
                                Map.of("text", prompt)
                        ))
                ),
                "generationConfig", Map.of(
                        "temperature", 0.3,
                        "responseMimeType", "application/json"
                )
        );

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        ResponseEntity<String> response = restTemplate.exchange(
                GEMINI_URL, HttpMethod.POST, request, String.class,
                model, apiKey
        );

        log.debug("Gemini raw response: {}", response.getBody());

        if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
            log.error("Gemini non-200: status={}, body={}", response.getStatusCode(), response.getBody());
            throw new AiServiceException("Gemini returned non-200 response");
        }

        // Extract text from Gemini response structure
        JsonNode root = objectMapper.readTree(response.getBody());
        String text = root
                .path("candidates").get(0)
                .path("content")
                .path("parts").get(0)
                .path("text")
                .asText();

        log.debug("Gemini response received, length: {}", text.length());
        return text;
    }
}

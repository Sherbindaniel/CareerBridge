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

import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class GeminiClient {

    private static final Logger log = LoggerFactory.getLogger(GeminiClient.class);

    private static final String GEMINI_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/{model}:generateContent?key={key}";

    private static final String OPENROUTER_URL =
            "https://openrouter.ai/api/v1/chat/completions";

    @Value("${gemini.api.key:}")
    private String apiKey;

    @Value("${openrouter.api.key:}")
    private String openRouterApiKey;

    @Value("${gemini.model:google/gemini-flash-1.5}")
    private String model;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    private final List<String> openRouterModels = List.of(
            "google/gemini-flash-1.5",
            "google/gemini-2.0-flash-exp:free",
            "deepseek/deepseek-chat",
            "meta-llama/llama-3.3-70b-instruct",
            "openai/gpt-4o-mini"
    );

    private final List<String> geminiModels = List.of(
            "gemini-1.5-flash",
            "gemini-2.0-flash",
            "gemini-1.5-pro",
            "gemini-2.0-flash-lite"
    );

    @jakarta.annotation.PostConstruct
    void init() {
        log.info("GeminiClient initialized — key prefix: {}, isOpenRouter: {}",
                apiKey != null && apiKey.length() > 6 ? apiKey.substring(0, 6) : "NONE",
                isOpenRouterKey(apiKey));
    }

    private boolean isOpenRouterKey(String key) {
        return key != null && (key.startsWith("sk-or-") || key.startsWith("sk-"));
    }

    public String call(String prompt) {
        return generateText(null, prompt);
    }

    public String generate(String systemPrompt, String userMessage) {
        return generateText(systemPrompt, userMessage);
    }

    public String generateWithHistory(String systemPrompt, List<String> history, String userMessage) {
        StringBuilder sb = new StringBuilder();
        if (history != null) {
            for (String msg : history) {
                sb.append(msg).append("\n");
            }
        }
        sb.append("Candidate: ").append(userMessage);
        return generateText(systemPrompt, sb.toString());
    }

    public String callGemini(String prompt) {
        return generateText(null, prompt);
    }

    public String generateText(String systemInstruction, String userPrompt) {
        return generateTextWithPdf(systemInstruction, userPrompt, null, null);
    }

    public String generateTextWithPdf(String systemInstruction, String userPrompt, byte[] pdfBytes, String mimeType) {
        if (isOpenRouterKey(apiKey)) {
            return callOpenRouterWithFallback(systemInstruction, userPrompt, pdfBytes);
        }

        List<String> modelsToTry = new ArrayList<>();
        if (model != null && !model.isBlank()) {
            modelsToTry.add(model);
        }
        for (String m : geminiModels) {
            if (!modelsToTry.contains(m)) {
                modelsToTry.add(m);
            }
        }

        Exception lastException = null;

        for (String targetModel : modelsToTry) {
            for (int attempt = 1; attempt <= 2; attempt++) {
                try {
                    log.info("Calling Gemini API with model: {} (attempt {})", targetModel, attempt);
                    return doCallGemini(targetModel, systemInstruction, userPrompt, pdfBytes, mimeType);
                } catch (HttpClientErrorException e) {
                    lastException = e;
                    if (e.getStatusCode() == HttpStatus.NOT_FOUND || e.getResponseBodyAsString().contains("404")) {
                        log.warn("Gemini model {} returned 404 NOT_FOUND. Trying fallback model...", targetModel);
                        break;
                    }
                    if (e.getStatusCode() == HttpStatus.TOO_MANY_REQUESTS || e.getResponseBodyAsString().contains("429")) {
                        log.warn("Gemini API rate limit 429 hit for model {}. Attempt {}/2...", targetModel, attempt);
                        if (attempt < 2) {
                            try { Thread.sleep(2000); } catch (InterruptedException ignored) {}
                            continue;
                        }
                    }
                    log.error("Gemini HTTP {} error: {}", e.getStatusCode(), e.getResponseBodyAsString());
                    break;
                } catch (HttpServerErrorException e) {
                    lastException = e;
                    log.error("Gemini server error {}: {}", e.getStatusCode(), e.getResponseBodyAsString());
                    break;
                } catch (Exception e) {
                    lastException = e;
                    log.warn("Gemini call failed for model {}: {}. Retrying...", targetModel, e.getMessage());
                }
            }
        }

        log.warn("Gemini exhausted all models. Falling back to OpenRouter...");
        if (openRouterApiKey != null && !openRouterApiKey.isBlank()) {
            return callOpenRouterWithFallback(systemInstruction, userPrompt, pdfBytes);
        }
        
        throw new AiServiceException("AI service unavailable. Last error: " + (lastException != null ? lastException.getMessage() : "Unknown"));
    }

    private String callOpenRouterWithFallback(String systemInstruction, String userPrompt, byte[] pdfBytes) {
        Exception lastException = null;

        for (String targetModel : openRouterModels) {
            try {
                log.info("Attempting OpenRouter call with model: {}", targetModel);
                return doCallOpenRouter(targetModel, systemInstruction, userPrompt, pdfBytes);
            } catch (HttpClientErrorException e) {
                lastException = e;
                log.warn("OpenRouter model {} failed (HTTP {}). Response: {}", targetModel, e.getStatusCode(), e.getResponseBodyAsString());
                if (e.getStatusCode() == HttpStatus.TOO_MANY_REQUESTS) {
                    try { Thread.sleep(1500); } catch (InterruptedException ignored) {}
                }
            } catch (Exception e) {
                lastException = e;
                log.warn("OpenRouter model {} failed: {}. Retrying next model...", targetModel, e.getMessage());
            }
        }

        throw new AiServiceException("OpenRouter failed across all fallback models. Last error: " + (lastException != null ? lastException.getMessage() : "Unknown"));
    }

    private String doCallOpenRouter(String modelName, String systemInstruction, String userPrompt, byte[] pdfBytes) throws Exception {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        String actualKey = isOpenRouterKey(apiKey) ? apiKey : openRouterApiKey;
        headers.set("Authorization", "Bearer " + (actualKey != null ? actualKey.trim() : ""));
        headers.set("HTTP-Referer", "http://localhost:8080");
        headers.set("X-Title", "CareerBridge");

        List<Map<String, String>> messages = new ArrayList<>();
        if (systemInstruction != null && !systemInstruction.isBlank()) {
            messages.add(Map.of("role", "system", "content", systemInstruction));
        }

        String content = userPrompt != null ? userPrompt : "Analyze curriculum";
        if (pdfBytes != null && pdfBytes.length > 0) {
            content += "\n[Attached Document Data Size: " + pdfBytes.length + " bytes]";
        }
        messages.add(Map.of("role", "user", "content", content));

        Map<String, Object> body = new HashMap<>();
        body.put("model", modelName);
        body.put("messages", messages);
        body.put("temperature", 0.3);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        ResponseEntity<String> response = restTemplate.exchange(
                OPENROUTER_URL, HttpMethod.POST, request, String.class
        );

        if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
            throw new AiServiceException("OpenRouter non-200 status: " + response.getStatusCode());
        }

        JsonNode root = objectMapper.readTree(response.getBody());
        String text = root.path("choices").get(0).path("message").path("content").asText();

        if (text == null || text.isBlank()) {
            throw new AiServiceException("Empty response from OpenRouter model: " + modelName);
        }

        log.info("OpenRouter response successful from model {}, length: {}", modelName, text.length());
        return text;
    }

    private String doCallGemini(String modelName, String systemInstruction, String userPrompt, byte[] pdfBytes, String mimeType) throws Exception {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> body = new HashMap<>();

        if (systemInstruction != null && !systemInstruction.isBlank()) {
            body.put("systemInstruction", Map.of(
                    "parts", List.of(Map.of("text", systemInstruction))
            ));
        }

        List<Map<String, Object>> parts = new ArrayList<>();
        if (userPrompt != null && !userPrompt.isBlank()) {
            parts.add(Map.of("text", userPrompt));
        }

        if (pdfBytes != null && pdfBytes.length > 0) {
            String base64Data = Base64.getEncoder().encodeToString(pdfBytes);
            String effectiveMime = (mimeType != null && !mimeType.isBlank()) ? mimeType : "application/pdf";
            parts.add(Map.of("inlineData", Map.of(
                    "mimeType", effectiveMime,
                    "data", base64Data
            )));
        }

        body.put("contents", List.of(Map.of("parts", parts)));
        body.put("generationConfig", Map.of(
                "temperature", 0.3,
                "responseMimeType", "application/json"
        ));

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        ResponseEntity<String> response = restTemplate.exchange(
                GEMINI_URL, HttpMethod.POST, request, String.class,
                modelName, apiKey
        );

        if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
            log.error("Gemini non-200: status={}, body={}", response.getStatusCode(), response.getBody());
            throw new AiServiceException("Gemini returned non-200 response");
        }

        JsonNode root = objectMapper.readTree(response.getBody());
        JsonNode candidateTextNode = root.path("candidates").get(0).path("content").path("parts").get(0).path("text");
        String text = candidateTextNode.asText();

        log.debug("Gemini response received from {}, length: {}", modelName, text.length());
        return text;
    }
}

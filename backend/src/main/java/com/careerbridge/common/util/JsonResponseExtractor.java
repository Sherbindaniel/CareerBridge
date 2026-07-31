package com.careerbridge.common.util;

import com.careerbridge.common.exception.InvalidAiResponseException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class JsonResponseExtractor {

    private static final Pattern JSON_FENCE =
            Pattern.compile("```(?:json)?\\s*([\\s\\S]*?)```", Pattern.CASE_INSENSITIVE);

    private final ObjectMapper objectMapper;

    public JsonResponseExtractor(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public JsonNode extractJsonNode(String rawText) {
        if (rawText == null || rawText.isBlank()) {
            throw new InvalidAiResponseException("Model returned empty content");
        }
        String candidate = unwrapMarkdownFence(rawText.trim());
        try {
            JsonNode node = objectMapper.readTree(candidate);
            if (!node.isObject() && !node.isArray()) {
                throw new InvalidAiResponseException("Expected JSON object or array");
            }
            return node;
        } catch (JsonProcessingException first) {
            String sliced = sliceFirstJsonValue(candidate);
            if (sliced == null) {
                throw new InvalidAiResponseException("Response is not valid JSON", first);
            }
            try {
                return objectMapper.readTree(sliced);
            } catch (JsonProcessingException second) {
                throw new InvalidAiResponseException("Response is not valid JSON", second);
            }
        }
    }

    public <T> T extract(String rawText, Class<T> type) {
        try {
            return objectMapper.treeToValue(extractJsonNode(rawText), type);
        } catch (JsonProcessingException e) {
            throw new InvalidAiResponseException("JSON does not match expected schema", e);
        }
    }

    private static String unwrapMarkdownFence(String text) {
        Matcher matcher = JSON_FENCE.matcher(text);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        return text;
    }

    private static String sliceFirstJsonValue(String text) {
        int objectStart = text.indexOf('{');
        int arrayStart = text.indexOf('[');
        int start;
        char open;
        char close;
        if (objectStart < 0 && arrayStart < 0) {
            return null;
        }
        if (arrayStart >= 0 && (objectStart < 0 || arrayStart < objectStart)) {
            start = arrayStart;
            open = '[';
            close = ']';
        } else {
            start = objectStart;
            open = '{';
            close = '}';
        }
        int depth = 0;
        boolean inString = false;
        boolean escaped = false;
        for (int i = start; i < text.length(); i++) {
            char c = text.charAt(i);
            if (inString) {
                if (escaped) {
                    escaped = false;
                } else if (c == '\\') {
                    escaped = true;
                } else if (c == '"') {
                    inString = false;
                }
                continue;
            }
            if (c == '"') {
                inString = true;
                continue;
            }
            if (c == open) {
                depth++;
            } else if (c == close) {
                depth--;
                if (depth == 0) {
                    return text.substring(start, i + 1);
                }
            }
        }
        return null;
    }
}

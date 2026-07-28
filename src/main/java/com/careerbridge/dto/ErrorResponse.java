package com.careerbridge.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(
        String code,
        String message,
        long timestamp
) {
    public static ErrorResponse of(String code, String message) {
        return new ErrorResponse(code, message, System.currentTimeMillis());
    }
}

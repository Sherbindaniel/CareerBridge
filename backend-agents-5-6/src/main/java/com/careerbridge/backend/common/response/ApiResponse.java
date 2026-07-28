package com.careerbridge.backend.common.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {
    private final boolean success;
    private final String message;
    private final String timestamp;
    private final T data;
    private final ErrorDetail error;

    private ApiResponse(boolean success, String message, T data, ErrorDetail error) {
        this.success = success;
        this.message = message;
        this.timestamp = LocalDateTime.now().toString();
        this.data = data;
        this.error = error;
    }

    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(true, message, data, null);
    }

    public static <T> ApiResponse<T> error(String message, String code, String details) {
        return new ApiResponse<>(false, message, null, new ErrorDetail(code, details));
    }

    @Getter
    public static class ErrorDetail {
        private final String code;
        private final String details;
        ErrorDetail(String code, String details) {
            this.code = code;
            this.details = details;
        }
    }
}

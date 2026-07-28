package com.careerbridge.backend.dto;

import lombok.Data;
import java.util.Map;

@Data
public class InterviewRequest {
    private String user_response;
    private Map<String, Object> resume_context;
}

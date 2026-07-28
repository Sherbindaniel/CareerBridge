package com.careerbridge.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class InterviewResponse {
    private String next_question;
    private String feedback;
}

package com.careerbridge.academic.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SyllabusAnalyzeRequest(
        String studentId,
        String syllabusText,
        String courseName,
        String semester
) {
}

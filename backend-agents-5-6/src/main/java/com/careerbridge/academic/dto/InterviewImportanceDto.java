package com.careerbridge.academic.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record InterviewImportanceDto(
        String topic,
        String importance,
        List<String> typicalQuestionTypes
) {
}

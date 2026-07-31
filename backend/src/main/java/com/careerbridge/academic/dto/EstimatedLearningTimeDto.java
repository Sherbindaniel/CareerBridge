package com.careerbridge.academic.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record EstimatedLearningTimeDto(
        Integer totalWeeks,
        Integer hoursPerWeek,
        Integer totalHours,
        String notes
) {
}

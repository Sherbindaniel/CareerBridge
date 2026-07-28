package com.careerbridge.dto.agent1;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record EstimatedLearningTimeDto(
        Integer totalWeeks,
        Integer hoursPerWeek,
        Integer totalHours,
        String notes
) {
}

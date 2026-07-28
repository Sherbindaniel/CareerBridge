package com.careerbridge.dto.agent2;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record EstimatedCompletionTimeDto(
        Integer weeks,
        Integer hoursTotal
) {
}

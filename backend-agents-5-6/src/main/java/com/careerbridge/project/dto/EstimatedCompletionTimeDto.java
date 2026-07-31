package com.careerbridge.project.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record EstimatedCompletionTimeDto(
        Integer weeks,
        Integer hoursTotal
) {
}

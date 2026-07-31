package com.careerbridge.academic.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record UnitDto(
        Integer unitNumber,
        String title,
        List<String> topics,
        Integer estimatedHours
) {
}

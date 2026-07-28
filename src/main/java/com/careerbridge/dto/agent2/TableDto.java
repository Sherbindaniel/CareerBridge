package com.careerbridge.dto.agent2;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record TableDto(
        String name,
        List<String> columns,
        String relationships
) {
}

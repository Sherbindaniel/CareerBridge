package com.careerbridge.project.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record RestApiEndpointDto(
        String method,
        String path,
        String description
) {
}

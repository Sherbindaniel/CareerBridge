package com.careerbridge.dto.agent2;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record RestApiEndpointDto(
        String method,
        String path,
        String description
) {
}

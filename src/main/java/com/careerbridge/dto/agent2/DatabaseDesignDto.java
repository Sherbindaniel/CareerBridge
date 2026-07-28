package com.careerbridge.dto.agent2;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DatabaseDesignDto(
        String databaseType,
        List<TableDto> tables,
        String notes 
) {
}

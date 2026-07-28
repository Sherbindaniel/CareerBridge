package com.careerbridge.dto.agent1;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record TopicPriorityDto(
        String topic,
        String priority,
        String rationale
) {
}

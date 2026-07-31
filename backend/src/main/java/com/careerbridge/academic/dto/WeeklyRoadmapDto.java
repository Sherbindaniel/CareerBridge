package com.careerbridge.academic.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record WeeklyRoadmapDto(
        Integer week,
        String focus,
        List<String> topicsToCover,
        List<String> activities,
        List<String> milestones
) {
}

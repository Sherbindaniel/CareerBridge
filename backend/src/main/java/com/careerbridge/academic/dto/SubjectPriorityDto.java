package com.careerbridge.academic.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SubjectPriorityDto(
        String subjectName,
        String importance,
        String rationale,
        List<String> keyTopics,
        Integer placementWeightagePercentage
) {
}

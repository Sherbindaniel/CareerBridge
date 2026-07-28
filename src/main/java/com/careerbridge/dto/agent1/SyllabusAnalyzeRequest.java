package com.careerbridge.dto.agent1;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SyllabusAnalyzeRequest(
        @NotBlank(message = "syllabusText is required when not uploading a PDF")
        @Size(min = 50, max = 100_000, message = "syllabusText must be between 50 and 100000 characters")
        String syllabusText,

        @Size(max = 200)
        String courseName,

        @Size(max = 100)
        String semester
) {
}

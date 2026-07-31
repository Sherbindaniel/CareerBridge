package com.careerbridge.resume;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Builder
public class SuggestionResponse {

    private UUID suggestionId;
    private String category;
    private String severity;
    private String suggestion;
    private Boolean accepted;

    public static SuggestionResponse from(ResumeSuggestionEntity entity) {
        return SuggestionResponse.builder()
                .suggestionId(entity.getId())
                .category(entity.getCategory())
                .severity(entity.getSeverity())
                .suggestion(entity.getSuggestion())
                .accepted(entity.getAccepted())
                .build();
    }
}

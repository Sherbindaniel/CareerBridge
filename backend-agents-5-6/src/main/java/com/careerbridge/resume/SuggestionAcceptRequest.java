package com.careerbridge.resume;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SuggestionAcceptRequest {

    @NotNull(message = "accepted field is required")
    private Boolean accepted;
}

package com.careerbridge.interview;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class StartSessionRequest {

    @NotNull(message = "studentId is required")
    private UUID studentId;

    @NotNull(message = "resumeVersionId is required")
    private UUID resumeVersionId;

    // Technical | HR | Mixed
    private String mode = "Technical";
}

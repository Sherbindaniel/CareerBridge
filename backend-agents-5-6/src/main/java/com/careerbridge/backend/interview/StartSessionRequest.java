package com.careerbridge.backend.interview;

import lombok.Data;
import java.util.UUID;

@Data
public class StartSessionRequest {
    private UUID studentId;
    private UUID resumeVersionId;
    private String mode;
}

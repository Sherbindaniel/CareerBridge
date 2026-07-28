package com.careerbridge.backend.interview;

import lombok.Data;
import java.util.UUID;

@Data
public class EvaluateSessionRequest {
    private UUID sessionId;
}

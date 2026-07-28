package com.careerbridge.backend.controller;

import com.careerbridge.backend.dto.ConfidenceRequest;
import com.careerbridge.backend.dto.ConfidenceResponse;
import com.careerbridge.backend.service.ConfidenceAnalyticsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/agent")
public class ConfidenceController {

    private final ConfidenceAnalyticsService confidenceService;

    public ConfidenceController(ConfidenceAnalyticsService confidenceService) {
        this.confidenceService = confidenceService;
    }

    @PostMapping("/confidence")
    public ResponseEntity<ConfidenceResponse> analyze(@RequestBody ConfidenceRequest request) {
        return ResponseEntity.ok(confidenceService.analyze(request));
    }
}

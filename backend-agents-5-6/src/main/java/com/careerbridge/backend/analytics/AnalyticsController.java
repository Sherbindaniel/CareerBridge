package com.careerbridge.backend.analytics;

import com.careerbridge.backend.common.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    // POST /api/analytics/confidence  (Agent 6)
    @PostMapping("/confidence")
    public ResponseEntity<ApiResponse<ConfidenceReportEntity>> saveReport(@RequestBody ConfidenceReportRequest request) {
        ConfidenceReportEntity report = analyticsService.saveReport(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Confidence report saved", report));
    }

    // GET /api/analytics/{sessionId}
    @GetMapping("/{sessionId}")
    public ResponseEntity<ApiResponse<ConfidenceReportEntity>> getReport(@PathVariable UUID sessionId) {
        return ResponseEntity.ok(ApiResponse.success("Confidence report retrieved", analyticsService.getReport(sessionId)));
    }
}

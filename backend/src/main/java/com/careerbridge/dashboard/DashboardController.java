package com.careerbridge.dashboard;

import com.careerbridge.common.util.UuidUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;

@RestController
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/api/dashboard/{studentId}")
    public ResponseEntity<Map<String, Object>> getDashboard(@PathVariable String studentId) {
        UUID sId = UuidUtil.parseUuidOrDefault(studentId);
        return ResponseEntity.ok(dashboardService.getStudentDashboard(sId));
    }
}

package com.careerbridge.backend.controller;

import com.careerbridge.backend.dto.AptitudeRequest;
import com.careerbridge.backend.service.Agent7Service;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/v1/agent7")
public class Agent7Controller {

    private final Agent7Service agent7Service;

    public Agent7Controller(Agent7Service agent7Service) {
        this.agent7Service = agent7Service;
    }

    @PostMapping("/diagnostic/aptitude")
    public ResponseEntity<String> generateAptitudeDiagnostic(@RequestBody AptitudeRequest request) {
        String jsonResult = agent7Service.generateAptitudeDiagnostic(request.getAptitudeLevel());
        return ResponseEntity.ok(jsonResult);
    }

    @PostMapping("/roadmap")
    public ResponseEntity<String> generateRoadmap(@RequestBody java.util.Map<String, Object> request) {
        String aptitudePerformance = request.getOrDefault("aptitudePerformance", "").toString();
        String submittedCode = request.getOrDefault("submittedCode", "").toString();
        String targetCompany = request.getOrDefault("targetCompany", "Tech Companies").toString();
        return ResponseEntity.ok(agent7Service.generateRoadmap(aptitudePerformance, submittedCode, targetCompany));
    }
}

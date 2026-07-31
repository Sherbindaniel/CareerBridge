package com.careerbridge.backend.controller;

import com.careerbridge.backend.service.Agent3Service;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;


@RestController
@RequestMapping("/api/v1/agent3")
public class Agent3Controller {

    private final Agent3Service agent3Service;

    public Agent3Controller(Agent3Service agent3Service) {
        this.agent3Service = agent3Service;
    }

    @PostMapping("/optimize")
    public ResponseEntity<Map<String, String>> optimizeResume(@RequestBody Map<String, String> request) {
        String optimized = agent3Service.optimizeResume(request);
        return ResponseEntity.ok(Map.of("optimizedResume", optimized));
    }
}

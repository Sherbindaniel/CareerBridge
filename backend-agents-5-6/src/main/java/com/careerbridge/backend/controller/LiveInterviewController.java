package com.careerbridge.backend.controller;

import com.careerbridge.backend.dto.Agent5ChatRequest;
import com.careerbridge.backend.dto.Agent6AnalyzeRequest;
import com.careerbridge.backend.service.LiveInterviewService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/v1")
public class LiveInterviewController {

    private final LiveInterviewService liveInterviewService;

    public LiveInterviewController(LiveInterviewService liveInterviewService) {
        this.liveInterviewService = liveInterviewService;
    }

    @PostMapping("/agent5/chat")
    public ResponseEntity<String> chatWithAgent5(@RequestBody Agent5ChatRequest request) {
        return ResponseEntity.ok(liveInterviewService.chatWithAgent5(request));
    }

    @PostMapping("/agent6/analyze")
    public ResponseEntity<String> analyzeAgent6(@RequestBody Agent6AnalyzeRequest request) {
        return ResponseEntity.ok(liveInterviewService.analyzeAgent6(request));
    }

    // Quick standalone test method to verify Gemini API works end-to-end
    @GetMapping("/test-gemini")
    public String testGemini() {
        try {
            System.out.println("Running Standalone Gemini Test Endpoint...");
            String result = liveInterviewService.testGeminiConnection();
            return "✅ GEMINI API SUCCESS:\n\n" + result;
        } catch (Exception e) {
            return "❌ GEMINI API FAILED: " + e.getMessage();
        }
    }
}

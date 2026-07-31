package com.careerbridge.backend.interview;

import com.careerbridge.backend.common.response.ApiResponse;
import com.careerbridge.backend.entity.InterviewSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/interviews")
@RequiredArgsConstructor
public class InterviewController {

    private final InterviewService interviewService;

    // POST /api/interviews/start
    @PostMapping("/start")
    public ResponseEntity<ApiResponse<Map<String, Object>>> startSession(@RequestBody StartSessionRequest request) {
        InterviewSession session = interviewService.startSession(request);
        Map<String, Object> data = Map.of(
                "sessionId", session.getId(),
                "studentId", session.getStudentId() != null ? session.getStudentId() : "",
                "mode", session.getMode() != null ? session.getMode() : "",
                "startedAt", session.getStartedAt() != null ? session.getStartedAt().toString() : ""
        );
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Interview session started", data));
    }

    // POST /api/interviews/evaluate  (Agent 5)
    @PostMapping("/evaluate")
    public ResponseEntity<ApiResponse<Map<String, Object>>> evaluate(@RequestBody EvaluateSessionRequest request) {
        Map<String, Object> result = interviewService.evaluateSession(request.getSessionId());
        return ResponseEntity.ok(ApiResponse.success("Session evaluated successfully", result));
    }

    // GET /api/interviews/{sessionId}
    @GetMapping("/{sessionId}")
    public ResponseEntity<ApiResponse<InterviewSession>> getSession(@PathVariable Long sessionId) {
        return ResponseEntity.ok(ApiResponse.success("Session retrieved", interviewService.getSession(sessionId)));
    }
}

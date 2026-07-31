package com.careerbridge.backend.controller;

import com.careerbridge.backend.entity.InterviewSession;
import com.careerbridge.backend.repository.SessionRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;


@RestController
@RequestMapping("/api/v1/sessions")
public class SessionController {

    private final SessionRepository sessionRepository;

    public SessionController(SessionRepository sessionRepository) {
        this.sessionRepository = sessionRepository;
    }

    @PostMapping("/save")
    public ResponseEntity<Map<String, Object>> saveSession(@RequestBody InterviewSession session) {
        InterviewSession savedSession = sessionRepository.save(session);
        return ResponseEntity.ok(Map.of(
                "success", true,
                "sessionId", savedSession.getId()
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getSession(@PathVariable Long id) {
        Optional<InterviewSession> session = sessionRepository.findById(id);
        if (session.isPresent()) {
            return ResponseEntity.ok(session.get());
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // ===================================================
    // Agent Handoff PATCH Endpoints (Multi-Agent Memory)
    // ===================================================

    /** Agent 3 → saves optimized resume after ATS optimization */
    @PatchMapping("/{id}/resume")
    public ResponseEntity<Map<String, Object>> patchResume(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        return sessionRepository.findById(id).map(session -> {
            if (body.containsKey("originalResume")) session.setOriginalResume(body.get("originalResume"));
            if (body.containsKey("optimizedResume")) session.setOptimizedResume(body.get("optimizedResume"));
            sessionRepository.save(session);
            Map<String, Object> response = Map.of("success", true, "message", "Resume context saved");
            return ResponseEntity.ok(response);
        }).orElse(ResponseEntity.notFound().build());
    }

    /** Agent 7 → saves aptitude score and career roadmap */
    @PatchMapping("/{id}/roadmap")
    public ResponseEntity<Map<String, Object>> patchRoadmap(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body) {
        return sessionRepository.findById(id).map(session -> {
            if (body.containsKey("aptitudeScore")) {
                session.setAptitudeScore(((Number) body.get("aptitudeScore")).intValue());
            }
            if (body.containsKey("roadmap")) session.setRoadmap((String) body.get("roadmap"));
            sessionRepository.save(session);
            Map<String, Object> response = Map.of("success", true, "message", "Roadmap context saved");
            return ResponseEntity.ok(response);
        }).orElse(ResponseEntity.notFound().build());
    }

    /** Agent 5 → saves final interview feedback */
    @PatchMapping("/{id}/feedback")
    public ResponseEntity<Map<String, Object>> patchFeedback(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        return sessionRepository.findById(id).map(session -> {
            if (body.containsKey("interviewFeedback")) session.setInterviewFeedback(body.get("interviewFeedback"));
            sessionRepository.save(session);
            Map<String, Object> response = Map.of("success", true, "message", "Interview feedback saved");
            return ResponseEntity.ok(response);
        }).orElse(ResponseEntity.notFound().build());
    }
}


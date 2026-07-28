package com.careerbridge.backend.controller;

import com.careerbridge.backend.dto.InterviewRequest;
import com.careerbridge.backend.dto.InterviewResponse;
import com.careerbridge.backend.service.InterviewerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/agent")
public class InterviewerController {

    private final InterviewerService interviewerService;

    public InterviewerController(InterviewerService interviewerService) {
        this.interviewerService = interviewerService;
    }

    @PostMapping("/interviewer")
    public ResponseEntity<InterviewResponse> interview(@RequestBody InterviewRequest request) {
        return ResponseEntity.ok(interviewerService.processResponse(request));
    }
}

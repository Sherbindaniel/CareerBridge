package com.careerbridge.interview;

import com.careerbridge.common.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/interview")
@RequiredArgsConstructor
@Tag(name = "Interview", description = "Agent 4 - Spoken English & Communication Coach")
public class InterviewController {

    private final InterviewService interviewService;

    @PostMapping("/start")
    @Operation(summary = "Start interview session - generates questions from resume using Gemini")
    public ResponseEntity<ApiResponse<StartSessionResponse>> startSession(
            @Valid @RequestBody StartSessionRequest request) {
        StartSessionResponse response = interviewService.startSession(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Interview session started", response));
    }

    @PostMapping("/submit-answer")
    @Operation(summary = "Submit answer - evaluates grammar, fluency, technical accuracy using Gemini")
    public ResponseEntity<ApiResponse<SubmitAnswerResponse>> submitAnswer(
            @Valid @RequestBody SubmitAnswerRequest request) {
        SubmitAnswerResponse response = interviewService.submitAnswer(request);
        return ResponseEntity.ok(ApiResponse.success("Answer evaluated", response));
    }
}

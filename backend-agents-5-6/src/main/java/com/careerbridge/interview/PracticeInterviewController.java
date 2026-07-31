package com.careerbridge.interview;

import com.careerbridge.common.response.ApiResponse;
import com.careerbridge.common.util.UuidUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping
@RequiredArgsConstructor
@Tag(name = "Interview", description = "Agent 4 - Spoken English & Communication Coach")
public class PracticeInterviewController {

    private final PracticeInterviewService practiceInterviewService;

    @PostMapping({"/api/interviews/practice/start", "/api/interview/practice/start"})
    @Operation(summary = "Start 5-question adaptive practice session")
    public ResponseEntity<ApiResponse<PracticeStartResponse>> startPracticeSession(
            @RequestBody Map<String, Object> body) {
        String studentIdStr = body.get("studentId") != null ? body.get("studentId").toString() : null;
        UUID studentId = UuidUtil.parseUuid(studentIdStr);
        PracticeStartResponse response = practiceInterviewService.startPracticeSession(studentId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Practice session started", response));
    }

    @PostMapping({"/api/interviews/practice/submit", "/api/interview/practice/submit"})
    @Operation(summary = "Submit practice answer - persists in DB and returns next question or final report")
    public ResponseEntity<ApiResponse<PracticeSubmitResponse>> submitPracticeAnswer(
            @Valid @RequestBody PracticeSubmitRequest request) {
        PracticeSubmitResponse response = practiceInterviewService.submitPracticeAnswer(request);
        return ResponseEntity.ok(ApiResponse.success("Practice answer processed", response));
    }

    @PostMapping({"/api/interview/start"})
    @Operation(summary = "Start interview session - generates questions from resume using Gemini")
    public ResponseEntity<ApiResponse<StartSessionResponse>> startSession(
            @Valid @RequestBody StartSessionRequest request) {
        StartSessionResponse response = practiceInterviewService.startSession(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Interview session started", response));
    }

    @PostMapping({"/api/interviews/questions", "/api/interview/questions"})
    @Operation(summary = "Generate adaptive questions for session")
    public ResponseEntity<ApiResponse<List<QuestionResponse>>> generateQuestions(
            @RequestBody Map<String, Object> body) {
        String sessStr = body.get("sessionId") != null ? body.get("sessionId").toString() : null;
        String studStr = body.get("studentId") != null ? body.get("studentId").toString() : null;
        String targetRole = body.get("targetRole") != null ? body.get("targetRole").toString() : null;

        UUID sessionId = UuidUtil.parseUuid(sessStr);
        UUID studentId = UuidUtil.parseUuid(studStr);

        List<QuestionResponse> questions = practiceInterviewService.generateQuestions(sessionId, studentId, targetRole);
        return ResponseEntity.ok(ApiResponse.success("Questions generated", questions));
    }

    @PostMapping({"/api/interviews/next-question", "/api/interview/next-question"})
    @Operation(summary = "Generate next adaptive question based on previous answer")
    public ResponseEntity<ApiResponse<AdaptiveQuestionResponse>> generateNextAdaptiveQuestion(
            @RequestBody AdaptiveQuestionRequest request) {
        AdaptiveQuestionResponse response = practiceInterviewService.generateNextAdaptiveQuestion(request);
        return ResponseEntity.ok(ApiResponse.success("Next adaptive question generated", response));
    }

    @PostMapping({"/api/interviews/session-report", "/api/interview/session-report"})
    @Operation(summary = "Generate comprehensive AI communication report for session")
    public ResponseEntity<ApiResponse<SessionReportResponse>> generateSessionReport(
            @RequestBody SessionReportRequest request) {
        SessionReportResponse response = practiceInterviewService.generateSessionReport(request);
        return ResponseEntity.ok(ApiResponse.success("Session report generated", response));
    }

    @PostMapping({"/api/interviews/answer", "/api/interviews/submit-answer", "/api/interview/submit-answer"})
    @Operation(summary = "Submit answer - evaluates grammar, fluency, technical accuracy using Gemini")
    public ResponseEntity<ApiResponse<SubmitAnswerResponse>> submitAnswer(
            @Valid @RequestBody SubmitAnswerRequest request) {
        SubmitAnswerResponse response = practiceInterviewService.submitAnswer(request);
        return ResponseEntity.ok(ApiResponse.success("Answer evaluated", response));
    }

    @GetMapping({"/api/interview/session/{sessionId}"})
    @Operation(summary = "Get interview session details")
    public ResponseEntity<ApiResponse<InterviewSessionEntity>> getSession(@PathVariable String sessionId) {
        UUID sId = UuidUtil.parseUuidOrDefault(sessionId);
        return ResponseEntity.ok(ApiResponse.success("Session details", practiceInterviewService.getSession(sId)));
    }
}

package com.careerbridge.resume;

import com.careerbridge.common.response.ApiResponse;
import com.careerbridge.common.util.UuidUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/resumes")
@RequiredArgsConstructor
@Tag(name = "Resume", description = "Agent 3 - Resume upload, review, and suggestions")
public class ResumeController {

    private final ResumeService resumeService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload resume PDF - extracts text and creates a new version")
    public ResponseEntity<ApiResponse<ResumeUploadResponse>> upload(
            @RequestParam(value = "studentId", required = false) String studentId,
            @RequestPart(value = "file", required = false) MultipartFile file,
            @RequestPart(value = "studentId", required = false) String studentIdStr) {

        String rawId = (studentId != null && !studentId.isBlank()) ? studentId : studentIdStr;
        UUID sId = UuidUtil.parseUuidOrDefault(rawId);

        if (file == null || file.isEmpty()) {
            return ResponseEntity.badRequest().body(ApiResponse.failure("File is empty", "EMPTY_FILE"));
        }

        String filename = file.getOriginalFilename();
        if (filename == null || !filename.toLowerCase().endsWith(".pdf")) {
            return ResponseEntity.badRequest().body(ApiResponse.failure("Only PDF files are accepted", "INVALID_FILE_TYPE"));
        }

        ResumeUploadResponse response = resumeService.upload(sId, file);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Resume uploaded successfully", response));
    }

    @GetMapping("/{studentId}")
    @Operation(summary = "Get current resume with all suggestions")
    public ResponseEntity<ApiResponse<ResumeResponse>> getByStudentId(
            @PathVariable String studentId) {
        UUID sId = UuidUtil.parseUuidOrDefault(studentId);
        ResumeResponse response = resumeService.getByStudentId(sId);
        return ResponseEntity.ok(ApiResponse.success("Resume retrieved", response));
    }

    @PostMapping("/review")
    @Operation(summary = "Agent 3 - Review resume with Gemini AI, generate ATS score and suggestions")
    public ResponseEntity<ApiResponse<ResumeReviewResponse>> review(
            @RequestParam(required = false) String studentId,
            @RequestBody(required = false) Map<String, Object> body) {

        String rawId = studentId;
        if ((rawId == null || rawId.isBlank()) && body != null && body.containsKey("studentId")) {
            rawId = body.get("studentId").toString();
        }

        UUID sId = UuidUtil.parseUuidOrDefault(rawId);

        ResumeReviewResponse response = resumeService.review(sId);
        return ResponseEntity.ok(ApiResponse.success("Resume reviewed successfully", response));
    }

    @PatchMapping("/suggestions/{suggestionId}")
    @Operation(summary = "Accept or reject a suggestion")
    public ResponseEntity<ApiResponse<SuggestionResponse>> acceptOrReject(
            @PathVariable String suggestionId,
            @RequestBody(required = false) SuggestionAcceptRequest request,
            @RequestParam(required = false) Boolean accepted) {

        UUID sugId = UuidUtil.parseUuidOrDefault(suggestionId);
        Boolean isAccepted = (request != null && request.getAccepted() != null) ? request.getAccepted() : accepted;
        if (isAccepted == null) {
            isAccepted = true;
        }

        SuggestionResponse response = resumeService.acceptOrRejectSuggestion(sugId, isAccepted);
        return ResponseEntity.ok(ApiResponse.success("Suggestion updated successfully", response));
    }
}

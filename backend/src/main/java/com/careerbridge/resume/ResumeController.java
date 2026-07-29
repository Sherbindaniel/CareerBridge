package com.careerbridge.resume;

import com.careerbridge.common.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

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
            @RequestParam UUID studentId,
            @RequestParam("file") MultipartFile file) {

        if (file.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.failure("File is empty", "EMPTY_FILE"));
        }

        String filename = file.getOriginalFilename();
        if (filename == null || !filename.toLowerCase().endsWith(".pdf")) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.failure("Only PDF files are accepted", "INVALID_FILE_TYPE"));
        }

        ResumeUploadResponse response = resumeService.upload(studentId, file);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Resume uploaded successfully", response));
    }

    @GetMapping("/{studentId}")
    @Operation(summary = "Get current resume with all suggestions")
    public ResponseEntity<ApiResponse<ResumeResponse>> getByStudentId(
            @PathVariable UUID studentId) {
        ResumeResponse response = resumeService.getByStudentId(studentId);
        return ResponseEntity.ok(ApiResponse.success("Resume retrieved", response));
    }

    @PostMapping("/review")
    @Operation(summary = "Agent 3 - Review resume with Gemini AI, generate ATS score and suggestions")
    public ResponseEntity<ApiResponse<ResumeReviewResponse>> review(
            @RequestParam UUID studentId) {
        ResumeReviewResponse response = resumeService.review(studentId);
        return ResponseEntity.ok(ApiResponse.success("Resume reviewed successfully", response));
    }
}

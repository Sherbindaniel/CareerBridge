package com.careerbridge.controller;

import com.careerbridge.dto.agent1.SyllabusAnalysisResponse;
import com.careerbridge.dto.agent1.SyllabusAnalyzeRequest;
import com.careerbridge.dto.agent2.ProjectRecommendRequest;
import com.careerbridge.dto.agent2.ProjectRecommendResponse;
import com.careerbridge.service.ProjectMentorService;
import com.careerbridge.service.SyllabusAnalyzerService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/agent1")
@Validated
public class SyllabusAnalyzerController {

    private final SyllabusAnalyzerService syllabusAnalyzerService;

    public SyllabusAnalyzerController(SyllabusAnalyzerService syllabusAnalyzerService) {
        this.syllabusAnalyzerService = syllabusAnalyzerService;
    }

    /**
     * Analyze syllabus from plain text (JSON body). Use this from mobile/web clients without file upload.
     */
    @PostMapping(value = "/analyze-syllabus", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<SyllabusAnalysisResponse> analyzeSyllabusJson(
            @Valid @RequestBody SyllabusAnalyzeRequest request
    ) {
        SyllabusAnalysisResponse result = syllabusAnalyzerService.analyzeText(
                request.syllabusText(),
                request.courseName(),
                request.semester()
        );
        return ResponseEntity.ok(result);
    }

    /**
     * Analyze syllabus from PDF (multipart). Optional form fields: courseName, semester, notes.
     */
    @PostMapping(value = "/analyze-syllabus", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<SyllabusAnalysisResponse> analyzeSyllabusPdf(
            @RequestPart("syllabusPdf") MultipartFile syllabusPdf,
            @RequestPart(value = "courseName", required = false) String courseName,
            @RequestPart(value = "semester", required = false) String semester,
            @RequestPart(value = "notes", required = false) String notes
    ) {
        SyllabusAnalysisResponse result = syllabusAnalyzerService.analyzePdf(
                syllabusPdf, courseName, semester, notes
        );
        return ResponseEntity.ok(result);
    }
}

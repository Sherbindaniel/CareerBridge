package com.careerbridge.academic;

import com.careerbridge.academic.dto.SyllabusAnalysisResponse;
import com.careerbridge.academic.dto.SyllabusAnalyzeRequest;
import com.careerbridge.common.util.UuidUtil;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping
@Validated
public class AcademicController {

    private final AcademicService academicService;

    public AcademicController(AcademicService academicService) {
        this.academicService = academicService;
    }

    @PostMapping(value = {"/api/academic/upload", "/api/agent1/analyze-syllabus"}, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<SyllabusAnalysisResponse> uploadSyllabusPdf(
            @RequestParam(value = "files", required = false) List<MultipartFile> files,
            @RequestPart(value = "file", required = false) MultipartFile file,
            @RequestPart(value = "syllabusPdf", required = false) MultipartFile syllabusPdf,
            @RequestParam(value = "studentId", required = false) String studentId,
            @RequestParam(value = "notes", required = false) String notes
    ) {
        List<MultipartFile> uploadFiles = new ArrayList<>();
        if (files != null && !files.isEmpty()) {
            uploadFiles.addAll(files);
        }
        if (file != null && !file.isEmpty()) {
            uploadFiles.add(file);
        }
        if (syllabusPdf != null && !syllabusPdf.isEmpty()) {
            uploadFiles.add(syllabusPdf);
        }

        UUID sId = UuidUtil.parseUuid(studentId);
        SyllabusAnalysisResponse result = academicService.analyzeFiles(uploadFiles, notes, sId);
        return ResponseEntity.ok(result);
    }

    @PostMapping(value = {"/api/academic/upload", "/api/agent1/analyze-syllabus"}, consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<SyllabusAnalysisResponse> uploadSyllabusJson(
            @Valid @RequestBody SyllabusAnalyzeRequest request
    ) {
        UUID sId = UuidUtil.parseUuid(request.studentId());
        SyllabusAnalysisResponse result = academicService.analyzeText(request.syllabusText(), sId);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/api/academic/{studentId}")
    public ResponseEntity<AcademicProfileEntity> getAcademicProfile(@PathVariable String studentId) {
        UUID sId = UuidUtil.parseUuid(studentId);
        return ResponseEntity.ok(academicService.getProfileByStudentId(sId));
    }

    @GetMapping("/api/academic/analysis/{studentId}")
    public ResponseEntity<SyllabusAnalysisResponse> getSavedAnalysis(@PathVariable String studentId) {
        UUID sId = UuidUtil.parseUuid(studentId);
        SyllabusAnalysisResponse saved = academicService.getSavedAnalysis(sId);
        if (saved != null) {
            return ResponseEntity.ok(saved);
        }
        return ResponseEntity.notFound().build();
    }
}

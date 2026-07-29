package com.careerbridge.resume;

import com.careerbridge.ai.gemini.GeminiClient;
import com.careerbridge.ai.gemini.GeminiResumeReviewResult;
import com.careerbridge.ai.prompt.PromptTemplates;
import com.careerbridge.common.exception.AiServiceException;
import com.careerbridge.common.exception.DuplicateResourceException;
import com.careerbridge.common.exception.ResourceNotFoundException;
import com.careerbridge.common.util.FileStorageUtil;
import com.careerbridge.common.util.PdfExtractor;
import com.careerbridge.student.StudentService;
import com.careerbridge.student.StudentEntity;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ResumeService {

    private static final Logger log = LoggerFactory.getLogger(ResumeService.class);

    private final ResumeRepository resumeRepository;
    private final ResumeVersionRepository resumeVersionRepository;
    private final ResumeSuggestionRepository resumeSuggestionRepository;
    private final StudentService studentService;
    private final PdfExtractor pdfExtractor;
    private final FileStorageUtil fileStorageUtil;
    private final GeminiClient geminiClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Transactional
    public ResumeUploadResponse upload(UUID studentId, MultipartFile file) {
        // Validate student exists
        studentService.getEntityById(studentId);

        // Extract text first (validates PDF before saving to disk)
        String plainText = pdfExtractor.extractText(file);

        // Save PDF to disk only after successful extraction
        String pdfPath = fileStorageUtil.saveFile(file, "resumes");

        ResumeEntity resume;
        int newVersion;

        if (resumeRepository.existsByStudentId(studentId)) {
            // Resume exists — create new version
            resume = resumeRepository.findByStudentId(studentId).get();
            newVersion = resume.getCurrentVersion() + 1;
            resume.setCurrentVersion(newVersion);
            resume.setPdfPath(pdfPath);
            resume.setPlainText(plainText);
            resume.setAtsScore(null);
            resumeRepository.save(resume);
            log.info("Updated resume for student: {}, version: {}", studentId, newVersion);
        } else {
            // First upload
            newVersion = 1;
            resume = ResumeEntity.builder()
                    .studentId(studentId)
                    .currentVersion(newVersion)
                    .pdfPath(pdfPath)
                    .plainText(plainText)
                    .build();
            resumeRepository.save(resume);
            log.info("Created resume for student: {}", studentId);
        }

        // Always create a new version record (never overwrite)
        ResumeVersionEntity version = ResumeVersionEntity.builder()
                .resumeId(resume.getId())
                .version(newVersion)
                .pdfPath(pdfPath)
                .plainText(plainText)
                .build();
        resumeVersionRepository.save(version);

        return ResumeUploadResponse.from(resume, version);
    }

    public ResumeResponse getByStudentId(UUID studentId) {
        ResumeEntity resume = resumeRepository.findByStudentId(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("No resume found for student: " + studentId));

        ResumeVersionEntity currentVersion = resumeVersionRepository
                .findByResumeIdAndVersion(resume.getId(), resume.getCurrentVersion())
                .orElseThrow(() -> new ResourceNotFoundException("Resume version not found"));

        List<SuggestionResponse> suggestions = resumeSuggestionRepository
                .findAllByResumeVersionId(currentVersion.getId())
                .stream()
                .map(SuggestionResponse::from)
                .toList();

        return ResumeResponse.from(resume, currentVersion, suggestions);
    }

    @Transactional
    public SuggestionResponse acceptOrRejectSuggestion(UUID suggestionId, Boolean accepted) {
        ResumeSuggestionEntity suggestion = resumeSuggestionRepository.findById(suggestionId)
                .orElseThrow(() -> new ResourceNotFoundException("Suggestion not found: " + suggestionId));
        suggestion.setAccepted(accepted);
        resumeSuggestionRepository.save(suggestion);
        log.info("Suggestion {} marked as accepted={}", suggestionId, accepted);
        return SuggestionResponse.from(suggestion);
    }

    // Called by Gemini integration later — saves suggestions from AI output
    @Transactional
    public void saveSuggestions(UUID resumeVersionId, Integer atsScore,
                                 List<ResumeSuggestionEntity> suggestions) {
        ResumeVersionEntity version = resumeVersionRepository.findById(resumeVersionId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume version not found: " + resumeVersionId));

        ResumeEntity resume = resumeRepository.findById(version.getResumeId())
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found"));

        resume.setAtsScore(atsScore);
        resumeRepository.save(resume);

        resumeSuggestionRepository.saveAll(suggestions);
        log.info("Saved {} suggestions for version: {}", suggestions.size(), resumeVersionId);
    }

    public ResumeVersionEntity getCurrentVersion(UUID studentId) {
        ResumeEntity resume = resumeRepository.findByStudentId(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("No resume found for student: " + studentId));
        return resumeVersionRepository
                .findByResumeIdAndVersion(resume.getId(), resume.getCurrentVersion())
                .orElseThrow(() -> new ResourceNotFoundException("Resume version not found"));
    }

    @Transactional
    public ResumeReviewResponse review(UUID studentId) {
        // 1. Load student
        StudentEntity student = studentService.getEntityById(studentId);

        // 2. Load current resume version
        ResumeVersionEntity version = getCurrentVersion(studentId);
        ResumeEntity resume = resumeRepository.findByStudentId(studentId).get();

        if (version.getPlainText() == null || version.getPlainText().isBlank()) {
            throw new IllegalArgumentException("Resume text is empty. Please re-upload your resume.");
        }

        // 3. Build prompt — backend assembles context, frontend sends nothing
        String prompt = PromptTemplates.resumeReview(
                student.getTargetRole(),
                version.getPlainText(),
                student.getTargetRole(),  // skills placeholder until Agent 1 is integrated
                "No projects yet"          // projects placeholder until Agent 2 is integrated
        );

        // 4. Call Gemini
        String geminiJson = geminiClient.call(prompt);

        // 5. Parse response
        GeminiResumeReviewResult result;
        try {
            result = objectMapper.readValue(geminiJson, GeminiResumeReviewResult.class);
        } catch (Exception e) {
            log.error("Failed to parse Gemini response: {}", geminiJson);
            throw new AiServiceException("AI returned an invalid response. Please try again.");
        }

        // 6. Save ATS score
        resume.setAtsScore(result.getAtsScore());
        resumeRepository.save(resume);

        // 7. Save suggestions
        List<ResumeSuggestionEntity> suggestions = result.getSuggestions().stream()
                .map(s -> ResumeSuggestionEntity.builder()
                        .resumeVersionId(version.getId())
                        .category(s.getCategory())
                        .severity(s.getSeverity())
                        .suggestion(s.getMessage())
                        .build())
                .toList();
        resumeSuggestionRepository.saveAll(suggestions);

        log.info("Resume reviewed for student: {}, ATS score: {}", studentId, result.getAtsScore());

        // 8. Build and return response
        return ResumeReviewResponse.builder()
                .resumeVersionId(version.getId())
                .atsScore(result.getAtsScore())
                .strengths(result.getStrengths())
                .missingKeywords(result.getMissingKeywords())
                .suggestions(suggestions.stream().map(SuggestionResponse::from).toList())
                .build();
    }
}

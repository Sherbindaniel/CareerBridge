package com.careerbridge.resume;

import com.careerbridge.ai.gemini.GeminiClient;
import com.careerbridge.ai.gemini.GeminiResumeReviewResult;
import com.careerbridge.ai.prompt.PromptTemplates;
import com.careerbridge.common.exception.AiServiceException;
import com.careerbridge.common.exception.ResourceNotFoundException;
import com.careerbridge.common.util.FileStorageUtil;
import com.careerbridge.common.util.JsonResponseExtractor;
import com.careerbridge.common.util.PdfExtractor;
import com.careerbridge.interview.PracticeSessionRepository;
import com.careerbridge.interview.InterviewSessionEntity;
import com.careerbridge.project.ProjectEntity;
import com.careerbridge.project.ProjectRepository;
import com.careerbridge.student.StudentEntity;
import com.careerbridge.student.StudentService;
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
    private final ProjectRepository projectRepository;
    private final PracticeSessionRepository practiceSessionRepository;
    private final StudentService studentService;
    private final PdfExtractor pdfExtractor;
    private final FileStorageUtil fileStorageUtil;
    private final GeminiClient geminiClient;
    private final JsonResponseExtractor jsonResponseExtractor;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Transactional
    public ResumeUploadResponse upload(UUID studentId, MultipartFile file) {
        StudentEntity student = studentService.getEntityById(studentId);
        UUID sId = student.getId();

        String plainText = pdfExtractor.extractText(file);
        String pdfPath = fileStorageUtil.saveFile(file, "resumes");

        ResumeEntity resume;
        int newVersion;

        if (resumeRepository.existsByStudentId(sId)) {
            resume = resumeRepository.findByStudentId(sId).get();
            newVersion = resume.getCurrentVersion() + 1;
            resume.setCurrentVersion(newVersion);
            resume.setPdfPath(pdfPath);
            resume.setPlainText(plainText);
            resume.setAtsScore(null);
            resumeRepository.save(resume);
            log.info("Updated resume for student: {}, version: {}", sId, newVersion);
        } else {
            newVersion = 1;
            resume = ResumeEntity.builder()
                    .studentId(sId)
                    .currentVersion(newVersion)
                    .pdfPath(pdfPath)
                    .plainText(plainText)
                    .build();
            resumeRepository.save(resume);
            log.info("Created resume for student: {}", sId);
        }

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
        StudentEntity student = studentService.getEntityById(studentId);
        UUID sId = student.getId();

        ResumeEntity resume = resumeRepository.findByStudentId(sId)
                .orElseThrow(() -> new ResourceNotFoundException("No resume found for student: " + sId));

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
        StudentEntity student = studentService.getEntityById(studentId);
        UUID sId = student.getId();

        ResumeEntity resume = resumeRepository.findByStudentId(sId)
                .orElseThrow(() -> new ResourceNotFoundException("No resume found for student: " + sId));

        return resumeVersionRepository
                .findByResumeIdAndVersion(resume.getId(), resume.getCurrentVersion())
                .orElseThrow(() -> new ResourceNotFoundException("Resume version not found"));
    }

    @Transactional
    public ResumeReviewResponse review(UUID studentId) {
        StudentEntity student = studentService.getEntityById(studentId);
        UUID sId = student.getId();

        ResumeVersionEntity version = getCurrentVersion(sId);
        ResumeEntity resume = resumeRepository.findByStudentId(sId).get();

        if (version.getPlainText() == null || version.getPlainText().isBlank()) {
            throw new IllegalArgumentException("Resume text is empty. Please re-upload your resume.");
        }

        // Aggregate holistic data
        List<ProjectEntity> projects = projectRepository.findByStudentId(sId);
        String projectContext = "Completed Projects:\n" + projects.stream()
                .filter(p -> "COMPLETED".equalsIgnoreCase(p.getStatus()))
                .map(p -> "- " + p.getTitle() + " (" + p.getTechStack() + "): " + p.getDescription())
                .reduce((a, b) -> a + "\n" + b)
                .orElse("No completed projects yet");

        List<InterviewSessionEntity> sessions = practiceSessionRepository.findByStudentId(sId);
        String testScores = "Recent Practice Scores:\n" + sessions.stream()
                .map(s -> "- Mode: " + s.getMode() + ", Score: " + s.getOverallScore() + "/100")
                .reduce((a, b) -> a + "\n" + b)
                .orElse("No practice scores available");

        String holisticContext = projectContext + "\n\n" + testScores;

        String prompt = PromptTemplates.resumeReview(
                student.getTargetRole(),
                version.getPlainText(),
                student.getTargetRole(),
                holisticContext
        );

        String raw = geminiClient.call(prompt);

        GeminiResumeReviewResult result;
        try {
            result = jsonResponseExtractor.extract(raw, GeminiResumeReviewResult.class);
        } catch (Exception e) {
            log.error("Failed to parse AI response: {}", raw);
            throw new AiServiceException("AI returned an invalid response. Please try again.");
        }

        resume.setAtsScore(result.getAtsScore());
        resumeRepository.save(resume);

        List<ResumeSuggestionEntity> suggestions = result.getSuggestions().stream()
                .map(s -> ResumeSuggestionEntity.builder()
                        .resumeVersionId(version.getId())
                        .category(s.getCategory())
                        .severity(s.getSeverity())
                        .suggestion(s.getMessage())
                        .build())
                .toList();
        resumeSuggestionRepository.saveAll(suggestions);

        log.info("Resume reviewed for student: {}, ATS score: {}", sId, result.getAtsScore());

        return ResumeReviewResponse.builder()
                .resumeVersionId(version.getId())
                .atsScore(result.getAtsScore())
                .strengths(result.getStrengths())
                .missingKeywords(result.getMissingKeywords())
                .suggestions(suggestions.stream().map(SuggestionResponse::from).toList())
                .build();
    }
}

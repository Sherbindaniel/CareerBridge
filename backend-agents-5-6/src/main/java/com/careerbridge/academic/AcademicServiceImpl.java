package com.careerbridge.academic;

import com.careerbridge.academic.dto.SubjectPriorityDto;
import com.careerbridge.academic.dto.SyllabusAnalysisResponse;
import com.careerbridge.academic.prompt.SyllabusAnalyzerPrompts;
import com.careerbridge.ai.gemini.GeminiService;
import com.careerbridge.common.exception.ResourceNotFoundException;
import com.careerbridge.common.util.AgentResponseValidator;
import com.careerbridge.common.util.PdfExtractor;
import com.careerbridge.student.StudentEntity;
import com.careerbridge.student.StudentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@Service
public class AcademicServiceImpl implements AcademicService {

    private static final Logger log = LoggerFactory.getLogger(AcademicServiceImpl.class);

    private final GeminiService geminiService;
    private final AgentResponseValidator responseValidator;
    private final AcademicProfileRepository academicProfileRepository;
    private final StudentService studentService;
    private final PdfExtractor pdfExtractor;
    private final ObjectMapper objectMapper;

    public AcademicServiceImpl(
            GeminiService geminiService,
            AgentResponseValidator responseValidator,
            AcademicProfileRepository academicProfileRepository,
            StudentService studentService,
            PdfExtractor pdfExtractor,
            ObjectMapper objectMapper
    ) {
        this.geminiService = geminiService;
        this.responseValidator = responseValidator;
        this.academicProfileRepository = academicProfileRepository;
        this.studentService = studentService;
        this.pdfExtractor = pdfExtractor;
        this.objectMapper = objectMapper;
    }

    @Override
    public SyllabusAnalysisResponse analyzeText(String syllabusText, UUID studentId) {
        String userPrompt = SyllabusAnalyzerPrompts.userPromptForText(syllabusText);
        SyllabusAnalysisResponse response = geminiService.generateJson(
                SyllabusAnalyzerPrompts.SYSTEM_INSTRUCTION,
                userPrompt,
                SyllabusAnalysisResponse.class
        );
        responseValidator.validate(response);
        normalizeSubjectWeightages(response);
        saveOrUpdateProfile(studentId, response);
        return response;
    }

    @Override
    public SyllabusAnalysisResponse analyzeFiles(
            List<MultipartFile> syllabusFiles,
            String notes,
            UUID studentId
    ) {
        if (syllabusFiles == null || syllabusFiles.isEmpty()) {
            if (studentId != null) {
                SyllabusAnalysisResponse existing = getSavedAnalysis(studentId);
                if (existing != null) {
                    return existing;
                }
            }
            throw new IllegalArgumentException("At least one syllabus file is required");
        }

        StringBuilder combinedText = new StringBuilder();
        int validCount = 0;

        for (int i = 0; i < syllabusFiles.size(); i++) {
            MultipartFile file = syllabusFiles.get(i);
            if (file != null && !file.isEmpty()) {
                validCount++;
                try {
                    String extracted = pdfExtractor.extractText(file);
                    combinedText.append("\n--- SYLLABUS FILE ").append(validCount).append(" (").append(file.getOriginalFilename()).append(") ---\n");
                    combinedText.append(extracted).append("\n");
                } catch (Exception e) {
                    combinedText.append("\n--- SYLLABUS FILE ").append(validCount).append(" (").append(file.getOriginalFilename()).append(") ---\n");
                    combinedText.append("(Text extraction failed for file: ").append(file.getOriginalFilename()).append(")\n");
                }
            }
        }

        if (validCount == 0) {
            throw new IllegalArgumentException("All uploaded files were empty");
        }

        String userPrompt = SyllabusAnalyzerPrompts.userPromptForMultipleFiles(validCount, notes) + "\n" + combinedText.toString();

        SyllabusAnalysisResponse response = geminiService.generateJson(
                SyllabusAnalyzerPrompts.SYSTEM_INSTRUCTION,
                userPrompt,
                SyllabusAnalysisResponse.class
        );
        responseValidator.validate(response);
        normalizeSubjectWeightages(response);

        saveOrUpdateProfile(studentId, response);
        return response;
    }

    @Override
    public AcademicProfileEntity getProfileByStudentId(UUID studentId) {
        return academicProfileRepository.findByStudentId(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Academic profile not found for student: " + studentId));
    }

    @Override
    public SyllabusAnalysisResponse getSavedAnalysis(UUID studentId) {
        AcademicProfileEntity profile = academicProfileRepository.findByStudentId(studentId).orElse(null);
        if (profile != null && profile.getPlacementTopics() != null && !profile.getPlacementTopics().isBlank()) {
            try {
                return objectMapper.readValue(profile.getPlacementTopics(), SyllabusAnalysisResponse.class);
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    private void saveOrUpdateProfile(UUID studentId, SyllabusAnalysisResponse response) {
        if (studentId == null) {
            studentId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        }

        StudentEntity student = studentService.getEntityById(studentId);
        UUID sId = student.getId();

        AcademicProfileEntity profile = academicProfileRepository.findByStudentId(sId)
                .orElseGet(() -> AcademicProfileEntity.builder().studentId(sId).build());

        try {
            profile.setPlacementTopics(objectMapper.writeValueAsString(response));
            profile.setSkills(objectMapper.writeValueAsString(response.topics()));
            profile.setStudyPlan(objectMapper.writeValueAsString(
                    response.weeklyStudyRoadmap() != null ? response.weeklyStudyRoadmap() : response.topicPriority()));
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize academic profile JSON", e);
        }

        AcademicProfileEntity saved = academicProfileRepository.save(profile);
        log.info("Successfully saved academic profile for studentId: {} (ID: {}) into database!", sId, saved.getId());
    }

    private void normalizeSubjectWeightages(SyllabusAnalysisResponse response) {
        if (response == null || response.subjectPriorities() == null || response.subjectPriorities().isEmpty()) {
            return;
        }
        List<SubjectPriorityDto> list = response.subjectPriorities();
        int totalSum = list.stream()
                .mapToInt(s -> s.placementWeightagePercentage() != null ? s.placementWeightagePercentage() : 0)
                .sum();

        if (totalSum == 100) {
            return;
        }

        int count = list.size();
        if (totalSum == 0) {
            int equalShare = 100 / count;
            int remainder = 100 % count;
            for (int i = 0; i < count; i++) {
                SubjectPriorityDto orig = list.get(i);
                int val = equalShare + (i == 0 ? remainder : 0);
                list.set(i, new SubjectPriorityDto(
                        orig.subjectName(), orig.importance(), orig.rationale(), orig.keyTopics(), val
                ));
            }
        } else {
            int currentSum = 0;
            for (int i = 0; i < count; i++) {
                SubjectPriorityDto orig = list.get(i);
                int oldVal = orig.placementWeightagePercentage() != null ? orig.placementWeightagePercentage() : 0;
                int newVal;
                if (i == count - 1) {
                    newVal = 100 - currentSum;
                } else {
                    newVal = Math.round((float) oldVal * 100 / totalSum);
                    currentSum += newVal;
                }
                list.set(i, new SubjectPriorityDto(
                        orig.subjectName(), orig.importance(), orig.rationale(), orig.keyTopics(), newVal
                ));
            }
        }
    }
}

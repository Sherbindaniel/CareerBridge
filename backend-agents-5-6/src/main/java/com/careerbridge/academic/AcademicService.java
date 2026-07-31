package com.careerbridge.academic;

import com.careerbridge.academic.dto.SyllabusAnalysisResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

public interface AcademicService {
    SyllabusAnalysisResponse analyzeText(String syllabusText, UUID studentId);
    SyllabusAnalysisResponse analyzeFiles(List<MultipartFile> syllabusFiles, String notes, UUID studentId);
    AcademicProfileEntity getProfileByStudentId(UUID studentId);
    SyllabusAnalysisResponse getSavedAnalysis(UUID studentId);
}

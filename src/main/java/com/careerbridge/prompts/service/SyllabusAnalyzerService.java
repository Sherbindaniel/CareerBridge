package com.careerbridge.service;

import com.careerbridge.dto.agent1.SyllabusAnalysisResponse;
import org.springframework.web.multipart.MultipartFile;

public interface SyllabusAnalyzerService {

    SyllabusAnalysisResponse analyzeText(String syllabusText, String courseName, String semester);

    SyllabusAnalysisResponse analyzePdf(MultipartFile syllabusPdf, String courseName, String semester, String notes);
}

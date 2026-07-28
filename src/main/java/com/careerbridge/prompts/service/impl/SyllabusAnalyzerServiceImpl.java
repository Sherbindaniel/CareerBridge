package com.careerbridge.service.impl;

import com.careerbridge.dto.agent1.SyllabusAnalysisResponse;
import com.careerbridge.prompts.SyllabusAnalyzerPrompts;
import com.careerbridge.service.GeminiService;
import com.careerbridge.service.SyllabusAnalyzerService;
import com.careerbridge.util.AgentResponseValidator;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
public class SyllabusAnalyzerServiceImpl implements SyllabusAnalyzerService {

    private static final long MAX_PDF_BYTES = 10L * 1024 * 1024;

    private final GeminiService geminiService;
    private final AgentResponseValidator responseValidator;

    public SyllabusAnalyzerServiceImpl(GeminiService geminiService, AgentResponseValidator responseValidator) {
        this.geminiService = geminiService;
        this.responseValidator = responseValidator;
    }

    @Override
    public SyllabusAnalysisResponse analyzeText(String syllabusText, String courseName, String semester) {
        String userPrompt = SyllabusAnalyzerPrompts.userPrompt(syllabusText, courseName, semester);
        SyllabusAnalysisResponse response = geminiService.generateJson(
                SyllabusAnalyzerPrompts.SYSTEM_INSTRUCTION,
                userPrompt,
                SyllabusAnalysisResponse.class
        );
        responseValidator.validate(response);
        return response;
    }

    @Override
    public SyllabusAnalysisResponse analyzePdf(
            MultipartFile syllabusPdf,
            String courseName,
            String semester,
            String notes
    ) {
        validatePdf(syllabusPdf);
        byte[] bytes = readBytes(syllabusPdf);
        String userPrompt = SyllabusAnalyzerPrompts.userPromptForPdf(courseName, semester, notes);
        SyllabusAnalysisResponse response = geminiService.generateJsonFromPdf(
                SyllabusAnalyzerPrompts.SYSTEM_INSTRUCTION,
                userPrompt,
                bytes,
                "application/pdf",
                SyllabusAnalysisResponse.class
        );
        responseValidator.validate(response);
        return response;
    }

    private static void validatePdf(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("syllabusPdf file is required and must not be empty");
        }
        String name = file.getOriginalFilename();
        String contentType = file.getContentType();
        boolean pdfName = name != null && name.toLowerCase().endsWith(".pdf");
        boolean pdfType = contentType != null && contentType.toLowerCase().contains("pdf");
        if (!pdfName && !pdfType) {
            throw new IllegalArgumentException("Uploaded file must be a PDF");
        }
        if (file.getSize() > MAX_PDF_BYTES) {
            throw new IllegalArgumentException("PDF must be 10 MB or smaller");
        }
    }

    private static byte[] readBytes(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException e) {
            throw new IllegalArgumentException("Could not read uploaded PDF", e);
        }
    }
}

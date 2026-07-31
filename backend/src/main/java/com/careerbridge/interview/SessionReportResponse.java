package com.careerbridge.interview;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessionReportResponse {
    private Integer overallScore;
    private Integer grammarScore;
    private Integer fluencyScore;
    private Integer vocabularyScore;
    private Integer clarityScore;
    private Integer confidenceScore;
    private List<String> strengths;
    private List<String> areasForImprovement;
    private List<String> improvedAnswers;
    private List<String> placementTips;
    private List<String> learningRoadmap;
    private String summary;
}

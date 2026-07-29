package com.careerbridge.ai.gemini;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class GeminiAnswerEvalResult {

    private Integer grammarScore;
    private Integer fluencyScore;
    private Integer technicalScore;
    private Integer vocabularyScore;
    private String correctedAnswer;
    private String betterAnswer;
    private List<String> tips;
}

package com.careerbridge.backend.dto;

import java.util.List;
import java.util.Map;

public class Agent6AnalyzeRequest {
    private List<Map<String, Object>> emotionPoints;
    private List<String> transcript;

    public List<Map<String, Object>> getEmotionPoints() {
        return emotionPoints;
    }

    public void setEmotionPoints(List<Map<String, Object>> emotionPoints) {
        this.emotionPoints = emotionPoints;
    }

    public List<String> getTranscript() {
        return transcript;
    }

    public void setTranscript(List<String> transcript) {
        this.transcript = transcript;
    }
}
